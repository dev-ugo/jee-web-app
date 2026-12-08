package com.s4m.jee.school;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import com.s4m.jee.school.domain.Book;
import com.s4m.jee.school.domain.Course;
import com.s4m.jee.school.domain.DashboardStats;
import com.s4m.jee.school.domain.Enrollment;
import com.s4m.jee.school.domain.EnrollmentStatus;
import com.s4m.jee.school.domain.Role;
import com.s4m.jee.school.domain.Room;
import com.s4m.jee.school.domain.Student;
import com.s4m.jee.school.domain.StudentDetail;
import com.s4m.jee.school.domain.User;
import com.s4m.jee.school.persistence.IntegrityAuditDao;
import com.s4m.jee.school.security.PasswordHasher;
import com.s4m.jee.school.service.DashboardServiceImpl;

/**
 * Standalone offline unit test suite verifying PBKDF2 security, domain entities,
 * grade average calculation, dashboard statistics, CSV formula neutralization,
 * and cascade rule metadata.
 */
public class UnitTestSuite {

    /**
     * Creates the unit test runner.
     */
    public UnitTestSuite() {
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Unit test failed: " + message);
        }
    }

    /**
     * Runs all offline unit checks.
     *
     * @param args unused CLI arguments
     */
    public static void main(String[] args) {
        testPasswordHasher();
        testDomainEntities();
        testStudentDetailAverage();
        testDashboardStatsAndRoles();
        testCsvSanitization();
        testCascadeRulesMetadata();
        System.out.println("OK: all offline unit tests passed.");
    }

    private static void testPasswordHasher() {
        String hash1 = PasswordHasher.hash("Secret123!");
        String hash2 = PasswordHasher.hash("Secret123!");
        check(!hash1.equals(hash2), "Each hash must use a unique random salt");
        check(PasswordHasher.verify("Secret123!", hash1), "Valid password must verify");
        check(!PasswordHasher.verify("WrongPass!", hash1), "Invalid password must fail");
        check(!PasswordHasher.verify("Secret123!", "invalid-format"), "Malformed hash must fail");
    }

    private static void testDomainEntities() {
        Room room = new Room(101, "S001", new BigDecimal("420.00"), 2, "Building A");
        room.setOccupantsCount(1);
        check(!room.isFull(), "Room 1/2 must not be full");
        check(room.getAvailableSpots() == 1, "Room 1/2 must have 1 available spot");
        room.setOccupantsCount(2);
        check(room.isFull(), "Room 2/2 must be full");
        check(room.getAvailableSpots() == 0, "Full room must have 0 available spots");

        Book book = new Book("CS-001", null, "Java EE", "Author", null);
        check(book.isAvailable(), "Book without borrower must be available");
        book.setBorrowerNumber("S001");
        book.setLoanDate(LocalDate.of(2026, 11, 1));
        check(!book.isAvailable(), "Book with borrower must not be available");

        Course course = new Course("JEE-101", "Java EE", 48, 6, 2, "Prof. X");
        course.setEnrolledCount(2);
        check(course.isFull(), "Course 2/2 must be full");
        check(course.getAvailableSeats() == 0, "Full course must have 0 available seats");
    }

    private static void testStudentDetailAverage() {
        Student student = new Student("S001", 101, "Alice", 21, "Paris");
        Enrollment e1 = new Enrollment("JEE-101", "S001", new BigDecimal("16.00"),
                EnrollmentStatus.PASSED, LocalDate.now());
        Enrollment e2 = new Enrollment("DB-201", "S001", new BigDecimal("12.00"),
                EnrollmentStatus.PASSED, LocalDate.now());
        Enrollment e3 = new Enrollment("SEC-301", "S001", new BigDecimal("2.00"),
                EnrollmentStatus.CANCELLED, LocalDate.now());
        StudentDetail detail = new StudentDetail(student, null, List.of(), List.of(e1, e2, e3));
        check(new BigDecimal("14.00").compareTo(detail.getAverageGrade()) == 0,
                "Average grade must exclude cancelled enrollments and equal 14.00");
    }

    private static void testDashboardStatsAndRoles() {
        DashboardStats stats = new DashboardStats();
        stats.setTotalRoomCapacity(10);
        stats.setHousedStudents(7);
        check(stats.getRoomOccupancyPercent() == 70, "Occupancy percentage must equal 70%");
        stats.setTotalBooks(5);
        stats.setBorrowedBooks(2);
        check(stats.getAvailableBooks() == 3, "Available books must equal 3");

        User admin = new User(1, "admin", "secret-hash", "Admin", Role.ADMIN, true, null);
        check(admin.isAdmin(), "ADMIN role must return isAdmin() == true");
        check(admin.withoutPasswordHash().getPasswordHash() == null,
                "withoutPasswordHash() must strip password hash");
        check(Role.fromString("ADMIN") == Role.ADMIN, "Role parsing for ADMIN");
        check(Role.fromString("unknown") == Role.USER, "Default role parsing to USER");
    }

    private static void testCsvSanitization() {
        check("'=SUM(A1:A2)".equals(DashboardServiceImpl.csvCell("=SUM(A1:A2)")),
                "Formulas starting with = must be neutralized");
        check("\"'=1;2\"".equals(DashboardServiceImpl.csvCell("=1;2")),
                "Cells containing semicolons must be quoted");
        check("Alice Martin".equals(DashboardServiceImpl.csvCell("Alice Martin")),
                "Plain text must remain unchanged");
    }

    private static void testCascadeRulesMetadata() {
        check(IntegrityAuditDao.getConfiguredCascadeRules().size() == 5,
                "All 5 relational cascade rules must be documented");
    }
}
