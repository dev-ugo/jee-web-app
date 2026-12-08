package com.s4m.jee.studentmanagement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import com.s4m.jee.studentmanagement.domain.Chambre;
import com.s4m.jee.studentmanagement.domain.DashboardStats;
import com.s4m.jee.studentmanagement.domain.Inscrit;
import com.s4m.jee.studentmanagement.domain.Livre;
import com.s4m.jee.studentmanagement.domain.Role;
import com.s4m.jee.studentmanagement.domain.Student;
import com.s4m.jee.studentmanagement.domain.StudentDetail;
import com.s4m.jee.studentmanagement.domain.UV;
import com.s4m.jee.studentmanagement.domain.User;
import com.s4m.jee.studentmanagement.persistence.IntegrityAuditDao;
import com.s4m.jee.studentmanagement.security.PasswordHasher;
import com.s4m.jee.studentmanagement.service.DashboardServiceImpl;

/**
 * Suite de tests unitaires autonomes vérifiant la sécurité PBKDF2, le modèle métier,
 * les calculs d'occupation/moyenne, la neutralisation CSV et les règles de cascade déclarées.
 */
public class ApplicationUnitTest {

    /**
     * Crée le lanceur de tests unitaires.
     */
    public ApplicationUnitTest() {
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Échec du test unitaire : " + message);
        }
    }

    /**
     * Exécute l'ensemble des vérifications unitaires hors-ligne.
     *
     * @param args arguments de ligne de commande (inutilisés)
     */
    public static void main(String[] args) {
        testPasswordHasher();
        testDomainEntities();
        testStudentDetailAverage();
        testDashboardStatsAndRoles();
        testCsvSanitization();
        testCascadeRulesMetadata();
        System.out.println("OK : tous les tests unitaires hors-ligne");
    }

    private static void testPasswordHasher() {
        String hash1 = PasswordHasher.hash("Secret123!");
        String hash2 = PasswordHasher.hash("Secret123!");
        check(!hash1.equals(hash2), "Chaque hachage doit utiliser un sel aléatoire différent");
        check(PasswordHasher.verify("Secret123!", hash1), "Le mot de passe correct doit être vérifié");
        check(!PasswordHasher.verify("WrongPass!", hash1), "Un mauvais mot de passe doit être rejeté");
        check(!PasswordHasher.verify("Secret123!", "invalid-format"), "Un hash malformé doit être rejeté");
    }

    private static void testDomainEntities() {
        Chambre chambre = new Chambre(101, 1, "E001", new BigDecimal("420.00"), 2, "Bâtiment A");
        chambre.setOccupantsCount(1);
        check(!chambre.isFull(), "Chambre 1/2 ne doit pas être complète");
        check(chambre.getAvailablePlaces() == 1, "1 place doit rester disponible");
        chambre.setOccupantsCount(2);
        check(chambre.isFull(), "Chambre 2/2 doit être complète");
        check(chambre.getAvailablePlaces() == 0, "0 place disponible quand complète");

        Livre livre = new Livre("INF-001", null, null, "Java EE", "Auteur", null);
        check(livre.isDisponible(), "Livre sans emprunteur doit être disponible");
        livre.setStudentNumber("E001");
        livre.setDatepret(LocalDate.of(2026, 11, 1));
        check(!livre.isDisponible(), "Livre avec emprunteur ne doit plus être disponible");

        UV uv = new UV("JEE-101", "Java EE", 48, 6, 2, "Prof. X");
        uv.setEnrolledCount(2);
        check(uv.isFull(), "UV 2/2 doit être complète");
        check(uv.getAvailablePlaces() == 0, "0 place disponible dans l'UV");
    }

    private static void testStudentDetailAverage() {
        Student student = new Student("E001", 101, "Alice", 21, "Paris");
        Inscrit i1 = new Inscrit("JEE-101", 1, "E001", new BigDecimal("16.00"), Inscrit.STATUS_VALIDE, LocalDate.now());
        Inscrit i2 = new Inscrit("BDD-201", 1, "E001", new BigDecimal("12.00"), Inscrit.STATUS_VALIDE, LocalDate.now());
        Inscrit i3 = new Inscrit("SEC-301", 1, "E001", new BigDecimal("2.00"), Inscrit.STATUS_ANNULE, LocalDate.now());
        StudentDetail detail = new StudentDetail(student, null, List.of(), List.of(i1, i2, i3));
        check(new BigDecimal("14.00").compareTo(detail.getAverageGrade()) == 0,
                "La moyenne doit exclure les inscriptions annulées et valoir 14.00");
    }

    private static void testDashboardStatsAndRoles() {
        DashboardStats stats = new DashboardStats();
        stats.setTotalRoomCapacity(10);
        stats.setHousedStudents(7);
        check(stats.getRoomOccupancyPercent() == 70, "Le taux d'occupation doit valoir 70%");
        stats.setTotalBooks(5);
        stats.setBorrowedBooks(2);
        check(stats.getAvailableBooks() == 3, "3 livres doivent être disponibles");

        User admin = new User(1, "admin", "secret-hash", "Admin", Role.ADMIN, true, null);
        check(admin.isAdmin(), "Le rôle ADMIN doit retourner isAdmin() == true");
        check(admin.withoutPasswordHash().getPasswordHash() == null,
                "withoutPasswordHash() doit retirer l'empreinte du mot de passe");
        check(Role.fromString("ADMIN") == Role.ADMIN, "Conversion ADMIN");
        check(Role.fromString("inconnu") == Role.USER, "Conversion par défaut USER");
    }

    private static void testCsvSanitization() {
        check("'=SUM(A1:A2)".equals(DashboardServiceImpl.csvCell("=SUM(A1:A2)")),
                "Les formules Excel commençant par = doivent être neutralisées");
        check("\"'=1;2\"".equals(DashboardServiceImpl.csvCell("=1;2")),
                "Les cellules contenant ; doivent être encadrées par des guillemets");
        check("Alice Martin".equals(DashboardServiceImpl.csvCell("Alice Martin")),
                "Texte normal inchangé");
    }

    private static void testCascadeRulesMetadata() {
        check(IntegrityAuditDao.getConfiguredCascadeRules().size() == 5,
                "Les 5 règles de cascade relationnelles doivent être documentées");
    }
}
