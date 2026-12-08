package com.s4m.jee.studentmanagement.persistence;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.UUID;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.Chambre;
import com.s4m.jee.studentmanagement.domain.IntegrityAuditReport;
import com.s4m.jee.studentmanagement.domain.Livre;
import com.s4m.jee.studentmanagement.domain.Role;
import com.s4m.jee.studentmanagement.domain.Student;
import com.s4m.jee.studentmanagement.domain.UV;
import com.s4m.jee.studentmanagement.result.OperationStatus;
import com.s4m.jee.studentmanagement.service.AuthService;
import com.s4m.jee.studentmanagement.service.BusinessException;
import com.s4m.jee.studentmanagement.service.ChambreService;
import com.s4m.jee.studentmanagement.service.DashboardService;
import com.s4m.jee.studentmanagement.service.InscritService;
import com.s4m.jee.studentmanagement.service.LivreService;
import com.s4m.jee.studentmanagement.service.ServiceRegistry;
import com.s4m.jee.studentmanagement.service.StudentService;
import com.s4m.jee.studentmanagement.service.UvService;

/**
 * Tests d'intégration JDBC complets couvrant :
 * <ul>
 *   <li>le DAO historique {@link StudentDao} et la résistance aux injections SQL,</li>
 *   <li>le CRUD et les règles métier de {@link Chambre}, {@link Livre}, {@link UV}, {@link com.s4m.jee.studentmanagement.domain.Inscrit} et {@link com.s4m.jee.studentmanagement.domain.User},</li>
 *   <li>la propagation réelle en cascade ({@code ON UPDATE CASCADE}, {@code ON DELETE CASCADE}, {@code ON DELETE SET NULL}) et l'audit d'intégrité.</li>
 * </ul>
 */
public class StudentDaoSmokeTest {

    /**
     * Crée le lanceur de tests d'intégration JDBC.
     */
    public StudentDaoSmokeTest() {
    }

    private static void check(boolean value, String message) {
        if (!value) {
            throw new AssertionError(message);
        }
    }

    /**
     * Exécute les tests d'intégration sur la base configurée et nettoie toutes les données créées.
     *
     * @param args arguments de ligne de commande (inutilisés)
     */
    public static void main(String[] args) {
        DatabaseInitializer.ensureSchemaAndSeed();

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String id = "TEST_" + suffix;
        String renamedId = "TEST_REN_" + suffix;
        String name = "O'Neil_" + id;
        String quotedId = id + "'quoted";
        String injectedNumber = "' OR num = '" + id + "' -- ";
        int room1 = 987654;
        int room2 = 987655;
        int roomRenamed = 987656;
        String bookCote = "TBOOK-" + suffix.toUpperCase();
        String bookCoteRenamed = "TBOOK2-" + suffix.toUpperCase();
        String uvCode = "TUV-" + suffix.toUpperCase();
        String uvCodeRenamed = "TUV2-" + suffix.toUpperCase();
        String testUser = "tuser_" + suffix.toLowerCase();

        ChambreService chambreService = ServiceRegistry.chambres();
        StudentService studentService = ServiceRegistry.students();
        LivreService livreService = ServiceRegistry.livres();
        UvService uvService = ServiceRegistry.uvs();
        InscritService inscritService = ServiceRegistry.inscrits();
        AuthService authService = ServiceRegistry.auth();
        DashboardService dashboardService = ServiceRegistry.dashboard();

        try {
            // Préparation de chambres valides pour la contrainte fk_eleve_chambre
            chambreService.createChambre(new Chambre(room1, null, null, new BigDecimal("400.00"), 1, "Test A"));
            chambreService.createChambre(new Chambre(room2, null, null, new BigDecimal("450.00"), 2, "Test B"));

            // 1. Parcours historique StudentDao + résistance injection SQL
            check(StudentDao.findByNumber(id).getActionCode() == 0, "Absent");
            check(StudentDao.add(new Student(id, 0, name, 22, "Rue de l'ecole")) == 1, "Ajout");
            check(name.equals(StudentDao.findByNumber(id).getStudent().getName()), "Recherche numero");
            check(StudentDao.add(new Student(id, 0, name, 22, "Test")) == OperationStatus.GENERAL_ERROR, "Doublon");
            check(StudentDao.findByName(name).getStudents().size() == 1, "Recherche nom");
            String address = "Rue de l'école; SELECT 1 --";
            check(StudentDao.updateAddressByNumber(id, address) == 1, "Adresse avec apostrophe");
            check(address.equals(StudentDao.findByNumber(id).getStudent().getAddress()), "Lecture adresse");
            check(StudentDao.findByNumber(injectedNumber).getActionCode() == OperationStatus.EMPTY_RESULT,
                    "Injection recherche numero");
            check(StudentDao.findByName(injectedNumber).getActionCode() == OperationStatus.EMPTY_RESULT,
                    "Injection recherche nom");
            check(StudentDao.updateAddressByNumber(injectedNumber, "Injected") == 0, "Injection modification adresse");
            check(address.equals(StudentDao.findByNumber(id).getStudent().getAddress()), "Adresse preservee");
            check(StudentDao.updateRoomNumberByNumber(injectedNumber, room2) == 0, "Injection modification salle");
            check(StudentDao.findByNumber(id).getStudent().getRoomNumber() == 0, "Salle preservee");
            check(StudentDao.deleteByNumber(injectedNumber) == 0, "Injection suppression");
            check(StudentDao.findByNumber(id).getActionCode() == OperationStatus.SUCCESS_RESULT, "Eleve preserve");

            check(StudentDao.add(new Student(quotedId, 0, name, 22, address)) == 1, "Numero avec apostrophe");
            check(StudentDao.updateAddressByNumber(quotedId, address) == 1, "Adresse par numero avec apostrophe");
            check(StudentDao.updateRoomNumberByNumber(quotedId, room2) == 1, "Salle par numero avec apostrophe");
            check(StudentDao.findByNumber(quotedId).getStudent().getRoomNumber() == room2, "Lecture numero avec apostrophe");
            check(StudentDao.deleteByNumber(quotedId) == 1, "Suppression numero avec apostrophe");

            check(StudentDao.updateRoomNumberByNumber(id, room1) == 1, "Chambre");
            check(StudentDao.findByRoomNumber(room1).getStudents().stream().anyMatch(e -> id.equals(e.getNumber())),
                    "Recherche chambre");
            check(StudentDao.findByBirthYear(Calendar.getInstance().get(Calendar.YEAR) - 22)
                    .getStudents().stream().anyMatch(e -> id.equals(e.getNumber())), "Annee naissance");
            check(StudentDao.findAll().getStudents().stream().anyMatch(e -> id.equals(e.getNumber())), "Liste");

            // 2. Test capacité chambre + Cascade ON UPDATE CASCADE sur chambre.no -> eleve.no
            CascadeReport roomRenameReport = chambreService.updateChambre(room1,
                    new Chambre(roomRenamed, null, null, new BigDecimal("410.00"), 1, "Test A2"));
            check(roomRenameReport.getUpdatedStudents() == 1, "Cascade renommage chambre -> 1 élève");
            check(studentService.findByNumber(id).orElseThrow().getRoomNumber() == roomRenamed,
                    "L'élève doit pointer vers le nouveau numéro de chambre");

            // 3. Test Livre + emprunt exclusif + historique + Cascade renommage cote
            livreService.createLivre(new Livre(bookCote, null, null, "Livre Test", "Auteur Test", null));
            livreService.borrowLivre(bookCote, id, LocalDate.now());
            boolean doubleBorrowBlocked = false;
            try {
                livreService.borrowLivre(bookCote, id, LocalDate.now());
            } catch (BusinessException expected) {
                doubleBorrowBlocked = true;
            }
            check(doubleBorrowBlocked, "Double emprunt simultané doit être refusé");
            livreService.updateLivre(bookCote, new Livre(bookCoteRenamed, null, null, "Livre Test Modifié", "Auteur", null));
            check(livreService.findHistory(bookCoteRenamed).size() == 1,
                    "Cascade renommage cote -> historique suivi");

            // 4. Test UV + Inscrit + anti-doublon + Cascade renommage UV
            uvService.createUv(new UV(uvCode, "UV Test", 30, 4, 10, "Prof. Test"));
            inscritService.enrollStudent(uvCode, id, new BigDecimal("15.50"), null);
            boolean duplicateEnrollBlocked = false;
            try {
                inscritService.enrollStudent(uvCode, id, null, null);
            } catch (BusinessException expected) {
                duplicateEnrollBlocked = true;
            }
            check(duplicateEnrollBlocked, "Double inscription à la même UV doit être refusée");
            uvService.updateUv(uvCode, new UV(uvCodeRenamed, "UV Test Renommée", 32, 4, 10, "Prof. Test"));
            check(inscritService.findByKey(uvCodeRenamed, id).isPresent(),
                    "Cascade renommage UV -> inscription suivie");

            // 5. Cascade renommage élève -> livre + inscrit
            Student current = studentService.findByNumber(id).orElseThrow();
            current.setNumber(renamedId);
            CascadeReport studentRename = studentService.updateStudent(id, current);
            check(studentRename.getReleasedBooks() == 1 && studentRename.getDeletedEnrollments() == 1,
                    "Cascade renommage élève -> livre et inscription mis à jour");
            check(inscritService.findByKey(uvCodeRenamed, renamedId).isPresent(),
                    "Inscription rattachée au nouveau numéro d'élève");

            // 6. Suppression en cascade élève -> livre restitué, inscription supprimée (0 orphelin)
            CascadeReport studentDelete = studentService.deleteStudent(renamedId);
            check(studentDelete.getReleasedBooks() == 1 && studentDelete.getDeletedEnrollments() == 1,
                    "Suppression en cascade élève");
            check(livreService.findByCote(bookCoteRenamed).orElseThrow().isDisponible(),
                    "Le livre doit redevenir disponible après suppression de l'emprunteur");
            check(inscritService.findByKey(uvCodeRenamed, renamedId).isEmpty(),
                    "L'inscription doit être supprimée en cascade sans orphelin");

            // 7. Test authentification PBKDF2 + comptes
            authService.createUser(testUser, "PassTest123!", "Utilisateur Test", Role.USER);
            check(authService.authenticate(testUser, "PassTest123!").isPresent(), "Auth valide");
            check(authService.authenticate(testUser, "WrongPass").isEmpty(), "Auth invalide rejetée");

            // 8. Audit d'intégrité référentielle
            IntegrityAuditReport audit = dashboardService.runIntegrityAudit();
            check(audit.isHealthy(), "L'audit d'intégrité doit confirmer 0 orphelin et 0 surcapacité");

            System.out.println("OK : tous les parcours DAO, services, authentification et cascades");
        } finally {
            // Nettoyage complet
            try { StudentDao.deleteByNumber(quotedId); } catch (Exception ignored) {}
            try { StudentDao.deleteByNumber(id); } catch (Exception ignored) {}
            try { StudentDao.deleteByNumber(renamedId); } catch (Exception ignored) {}
            try { livreService.deleteLivre(bookCote); } catch (Exception ignored) {}
            try { livreService.deleteLivre(bookCoteRenamed); } catch (Exception ignored) {}
            try { uvService.deleteUv(uvCode); } catch (Exception ignored) {}
            try { uvService.deleteUv(uvCodeRenamed); } catch (Exception ignored) {}
            try { chambreService.deleteChambre(room1); } catch (Exception ignored) {}
            try { chambreService.deleteChambre(room2); } catch (Exception ignored) {}
            try { chambreService.deleteChambre(roomRenamed); } catch (Exception ignored) {}
            try {
                new JdbcUserDao().findByUsername(testUser)
                        .ifPresent(u -> new JdbcUserDao().deleteById(u.getId()));
            } catch (Exception ignored) {}
        }
    }
}
