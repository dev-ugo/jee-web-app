package com.s4m.jee.studentmanagement.persistence;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import com.s4m.jee.studentmanagement.domain.CascadeRule;
import com.s4m.jee.studentmanagement.domain.CascadeType;
import com.s4m.jee.studentmanagement.domain.DashboardStats;
import com.s4m.jee.studentmanagement.domain.Inscrit;
import com.s4m.jee.studentmanagement.domain.IntegrityAuditReport;

/**
 * Exécute les requêtes agrégées du tableau de bord administrateur et l'audit d'intégrité
 * référentielle en temps réel sur l'ensemble du schéma relationnel.
 */
public class IntegrityAuditDao {

    /**
     * Crée un DAO d'audit et de statistiques globales.
     */
    public IntegrityAuditDao() {
    }

    /**
     * Calcule les indicateurs globaux de toutes les entités (élèves, chambres, livres, UV,
     * inscriptions et comptes utilisateurs).
     *
     * @return les statistiques agrégées du tableau de bord
     */
    public DashboardStats loadDashboardStats() {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = DatabaseConnection.openConnection()) {
            stats.setTotalStudents(queryInt(conn, "SELECT COUNT(*) FROM eleve"));
            stats.setHousedStudents(queryInt(conn, "SELECT COUNT(*) FROM eleve WHERE no IS NOT NULL"));
            stats.setTotalRooms(queryInt(conn, "SELECT COUNT(*) FROM chambre"));
            stats.setTotalRoomCapacity(queryInt(conn, "SELECT COALESCE(SUM(capacite), 0) FROM chambre"));
            stats.setOccupiedRooms(queryInt(conn, "SELECT COUNT(DISTINCT no) FROM eleve WHERE no IS NOT NULL"));
            stats.setTotalBooks(queryInt(conn, "SELECT COUNT(*) FROM livre"));
            stats.setBorrowedBooks(queryInt(conn, "SELECT COUNT(*) FROM livre WHERE eleve_num IS NOT NULL"));
            stats.setTotalUvs(queryInt(conn, "SELECT COUNT(*) FROM uv"));
            stats.setTotalUvCapacity(queryInt(conn, "SELECT COALESCE(SUM(capacite), 0) FROM uv"));
            stats.setTotalEnrollments(queryInt(conn, "SELECT COUNT(*) FROM inscrit"));
            stats.setValidatedEnrollments(queryInt(conn, "SELECT COUNT(*) FROM inscrit WHERE statut = 'VALIDE'"));
            stats.setAverageGrade(queryAverageGrade(conn));
            stats.setTotalUsers(queryInt(conn, "SELECT COUNT(*) FROM utilisateur"));
            stats.setAdminUsers(queryInt(conn, "SELECT COUNT(*) FROM utilisateur WHERE role = 'ADMIN'"));
            return stats;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de charger les statistiques globales.", ex, ex.getErrorCode());
        }
    }

    /**
     * Contrôle la cohérence référentielle de la base et retourne les règles de cascade actives.
     *
     * @return le rapport complet d'intégrité référentielle
     */
    public IntegrityAuditReport runIntegrityAudit() {
        try (Connection conn = DatabaseConnection.openConnection()) {
            int orphanStudentRooms = queryInt(conn,
                    "SELECT COUNT(*) FROM eleve e LEFT JOIN chambre c ON e.no = c.no WHERE e.no IS NOT NULL AND c.no IS NULL");
            int orphanBookBorrowers = queryInt(conn,
                    "SELECT COUNT(*) FROM livre l LEFT JOIN eleve e ON l.eleve_num = e.num WHERE l.eleve_num IS NOT NULL AND e.num IS NULL");
            int orphanEnrollStudents = queryInt(conn,
                    "SELECT COUNT(*) FROM inscrit i LEFT JOIN eleve e ON i.eleve_num = e.num WHERE e.num IS NULL");
            int orphanEnrollUvs = queryInt(conn,
                    "SELECT COUNT(*) FROM inscrit i LEFT JOIN uv u ON i.code = u.code WHERE u.code IS NULL");
            int overCapacityRooms = queryInt(conn,
                    "SELECT COUNT(*) FROM chambre c WHERE (SELECT COUNT(*) FROM eleve e WHERE e.no = c.no) > c.capacite");
            int overCapacityUvs = queryInt(conn,
                    "SELECT COUNT(*) FROM uv u WHERE (SELECT COUNT(*) FROM inscrit i WHERE i.code = u.code AND i.statut <> '"
                            + Inscrit.STATUS_ANNULE + "') > u.capacite");
            return new IntegrityAuditReport(
                    orphanStudentRooms,
                    orphanBookBorrowers,
                    orphanEnrollStudents,
                    orphanEnrollUvs,
                    overCapacityRooms,
                    overCapacityUvs,
                    getConfiguredCascadeRules());
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible d'exécuter l'audit d'intégrité.", ex, ex.getErrorCode());
        }
    }

    /**
     * Retourne la liste documentée de toutes les règles de cascade SQL et métier du projet.
     *
     * @return la liste des règles de cascade configurées
     */
    public static List<CascadeRule> getConfiguredCascadeRules() {
        return Arrays.asList(
                new CascadeRule(
                        "Chambre (chambre.no)",
                        "Élève (eleve.no)",
                        "fk_eleve_chambre",
                        "ON UPDATE CASCADE",
                        "ON DELETE SET NULL",
                        CascadeType.MERGE,
                        "Renommer le numéro d'une chambre met automatiquement à jour tous ses occupants ; supprimer une chambre libère ses occupants sans les supprimer."),
                new CascadeRule(
                        "Élève (eleve.num)",
                        "Livre (livre.eleve_num)",
                        "fk_livre_eleve",
                        "ON UPDATE CASCADE",
                        "ON DELETE SET NULL",
                        CascadeType.SET_NULL,
                        "Renommer le numéro d'un élève suit sur ses emprunts ; supprimer un élève restitue automatiquement ses livres et clôture leur historique."),
                new CascadeRule(
                        "Livre (livre.cote)",
                        "Historique (livre_historique.cote)",
                        "fk_hist_livre",
                        "ON UPDATE CASCADE",
                        "ON DELETE CASCADE",
                        CascadeType.ALL,
                        "Renommer la cote d'un livre met à jour tout son historique ; supprimer le livre supprime son historique sans laisser d'orphelins."),
                new CascadeRule(
                        "Élève (eleve.num)",
                        "Inscrit (inscrit.eleve_num)",
                        "fk_inscrit_eleve",
                        "ON UPDATE CASCADE",
                        "ON DELETE CASCADE",
                        CascadeType.ORPHAN_REMOVAL,
                        "Renommer un élève propage son numéro dans toutes ses inscriptions ; supprimer un élève supprime toutes ses inscriptions aux UV."),
                new CascadeRule(
                        "UV (uv.code)",
                        "Inscrit (inscrit.code)",
                        "fk_inscrit_uv",
                        "ON UPDATE CASCADE",
                        "ON DELETE CASCADE",
                        CascadeType.ALL,
                        "Renommer le code d'une UV propage la mise à jour vers tous les inscrits ; supprimer une UV supprime ses inscriptions sans orphelin."));
    }

    private static int queryInt(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = DatabaseConnection.prepare(conn, sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static BigDecimal queryAverageGrade(Connection conn) throws SQLException {
        String sql = "SELECT AVG(note) FROM inscrit WHERE note IS NOT NULL AND statut <> 'ANNULE'";
        try (PreparedStatement ps = DatabaseConnection.prepare(conn, sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                BigDecimal avg = rs.getBigDecimal(1);
                return avg != null ? avg.setScale(2, RoundingMode.HALF_UP) : null;
            }
            return null;
        }
    }
}
