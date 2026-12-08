package com.s4m.jee.studentmanagement.persistence;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.EmpruntHistorique;
import com.s4m.jee.studentmanagement.domain.Livre;

/**
 * Implémentation JDBC de {@link LivreRepository} gérant les emprunts atomiques et leur historique.
 */
public class JdbcLivreDao implements LivreRepository {

    /**
     * Crée un DAO JDBC pour les livres.
     */
    public JdbcLivreDao() {
    }

    @Override
    public Optional<Livre> findById(String id) {
        String sql = "SELECT l.cote, l.eleve_num, l.titre, l.auteur, l.datepret, e.nom AS borrower_name "
                + "FROM livre l LEFT JOIN eleve e ON l.eleve_num = e.num WHERE l.cote = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de consulter le livre.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Livre> findAll() {
        return search(null, null);
    }

    @Override
    public List<Livre> search(String keyword, String availability) {
        StringBuilder sql = new StringBuilder(
                "SELECT l.cote, l.eleve_num, l.titre, l.auteur, l.datepret, e.nom AS borrower_name "
                + "FROM livre l LEFT JOIN eleve e ON l.eleve_num = e.num WHERE 1=1");
        List<String> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (l.cote LIKE ? OR l.titre LIKE ? OR l.auteur LIKE ? OR e.nom LIKE ?)");
            String p = "%" + keyword.trim() + "%";
            params.add(p);
            params.add(p);
            params.add(p);
            params.add(p);
        }
        if ("available".equalsIgnoreCase(availability)) {
            sql.append(" AND l.eleve_num IS NULL");
        } else if ("borrowed".equalsIgnoreCase(availability)) {
            sql.append(" AND l.eleve_num IS NOT NULL");
        }
        sql.append(" ORDER BY l.cote ASC");

        List<Livre> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de lister les livres.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Livre> findByBorrower(String studentNumber) {
        String sql = "SELECT l.cote, l.eleve_num, l.titre, l.auteur, l.datepret, e.nom AS borrower_name "
                + "FROM livre l LEFT JOIN eleve e ON l.eleve_num = e.num WHERE l.eleve_num = ? ORDER BY l.datepret DESC";
        List<Livre> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de lire les livres empruntés.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean create(Livre entity) {
        String sql = "INSERT INTO livre (cote, eleve_num, titre, auteur, datepret) VALUES (?, NULL, ?, ?, NULL)";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, entity.getCote());
            ps.setString(2, entity.getTitre());
            ps.setString(3, entity.getAuteur());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de créer le livre.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean update(String originalCote, Livre updated) {
        String sql = "UPDATE livre SET cote = ?, titre = ?, auteur = ? WHERE cote = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, updated.getCote());
            ps.setString(2, updated.getTitre());
            ps.setString(3, updated.getAuteur());
            ps.setString(4, originalCote);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de modifier le livre.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM livre WHERE cote = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de supprimer le livre.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean borrowBook(String cote, String studentNumber, String studentNameSnapshot, LocalDate datePret) {
        // Condition eleve_num IS NULL garantit atomiquement l'impossibilité d'un double emprunt simultané
        String updateSql = "UPDATE livre SET eleve_num = ?, datepret = ? WHERE cote = ? AND eleve_num IS NULL";
        String historySql = "INSERT INTO livre_historique (cote, eleve_num, eleve_nom_snapshot, date_emprunt, date_retour) "
                + "VALUES (?, ?, ?, ?, NULL)";
        try (Connection conn = DatabaseConnection.openConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUpdate = DatabaseConnection.prepare(conn, updateSql);
                 PreparedStatement psHist = DatabaseConnection.prepare(conn, historySql)) {
                Date sqlDate = Date.valueOf(datePret);
                psUpdate.setString(1, studentNumber);
                psUpdate.setDate(2, sqlDate);
                psUpdate.setString(3, cote);
                int updated = psUpdate.executeUpdate();
                if (updated != 1) {
                    conn.rollback();
                    return false;
                }
                psHist.setString(1, cote);
                psHist.setString(2, studentNumber);
                psHist.setString(3, studentNameSnapshot);
                psHist.setDate(4, sqlDate);
                psHist.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible d'enregistrer l'emprunt.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean returnBook(String cote, LocalDate returnDate) {
        String updateSql = "UPDATE livre SET eleve_num = NULL, datepret = NULL WHERE cote = ? AND eleve_num IS NOT NULL";
        String historySql = "UPDATE livre_historique SET date_retour = ? WHERE cote = ? AND date_retour IS NULL";
        try (Connection conn = DatabaseConnection.openConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUpdate = DatabaseConnection.prepare(conn, updateSql);
                 PreparedStatement psHist = DatabaseConnection.prepare(conn, historySql)) {
                psUpdate.setString(1, cote);
                int updated = psUpdate.executeUpdate();
                if (updated != 1) {
                    conn.rollback();
                    return false;
                }
                psHist.setDate(1, Date.valueOf(returnDate));
                psHist.setString(2, cote);
                psHist.executeUpdate();
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible d'enregistrer le retour du livre.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int releaseAllByStudent(String studentNumber, LocalDate returnDate) {
        String updateBooks = "UPDATE livre SET eleve_num = NULL, datepret = NULL WHERE eleve_num = ?";
        String closeHist = "UPDATE livre_historique SET date_retour = ? WHERE eleve_num = ? AND date_retour IS NULL";
        try (Connection conn = DatabaseConnection.openConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psBooks = DatabaseConnection.prepare(conn, updateBooks);
                 PreparedStatement psHist = DatabaseConnection.prepare(conn, closeHist)) {
                psHist.setDate(1, Date.valueOf(returnDate));
                psHist.setString(2, studentNumber);
                psHist.executeUpdate();
                psBooks.setString(1, studentNumber);
                int count = psBooks.executeUpdate();
                conn.commit();
                return count;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de restituer les livres de l'élève.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<EmpruntHistorique> findHistoryByCote(String cote) {
        String sql = "SELECT h.id, h.cote, l.titre, h.eleve_num, h.eleve_nom_snapshot, h.date_emprunt, h.date_retour "
                + "FROM livre_historique h LEFT JOIN livre l ON h.cote = l.cote "
                + "WHERE h.cote = ? ORDER BY h.date_emprunt DESC, h.id DESC";
        List<EmpruntHistorique> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, cote);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapHistoryRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de lire l'historique des emprunts.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<EmpruntHistorique> findRecentHistory(int limit) {
        String sql = "SELECT h.id, h.cote, l.titre, h.eleve_num, h.eleve_nom_snapshot, h.date_emprunt, h.date_retour "
                + "FROM livre_historique h LEFT JOIN livre l ON h.cote = l.cote "
                + "ORDER BY h.id DESC LIMIT ?";
        List<EmpruntHistorique> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, Math.max(1, Math.min(limit, 100)));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapHistoryRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de lire les emprunts récents.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int countHistoryByCote(String cote) {
        String sql = "SELECT COUNT(*) FROM livre_historique WHERE cote = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, cote);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de compter l'historique du livre.", ex, ex.getErrorCode());
        }
    }

    private static Livre mapRow(ResultSet rs) throws SQLException {
        String studentNum = rs.getString("eleve_num");
        Date sqlDate = rs.getDate("datepret");
        Integer parsedNum = null;
        if (studentNum != null && !studentNum.isBlank()) {
            try {
                parsedNum = Integer.valueOf(studentNum.trim());
            } catch (NumberFormatException ignored) {
                parsedNum = null;
            }
        }
        Livre livre = new Livre(
                rs.getString("cote"),
                parsedNum,
                studentNum,
                rs.getString("titre"),
                rs.getString("auteur"),
                sqlDate != null ? sqlDate.toLocalDate() : null);
        livre.setBorrowerName(rs.getString("borrower_name"));
        return livre;
    }

    private static EmpruntHistorique mapHistoryRow(ResultSet rs) throws SQLException {
        Date emprunt = rs.getDate("date_emprunt");
        Date retour = rs.getDate("date_retour");
        return new EmpruntHistorique(
                rs.getInt("id"),
                rs.getString("cote"),
                rs.getString("titre"),
                rs.getString("eleve_num"),
                rs.getString("eleve_nom_snapshot"),
                emprunt != null ? emprunt.toLocalDate() : null,
                retour != null ? retour.toLocalDate() : null);
    }
}
