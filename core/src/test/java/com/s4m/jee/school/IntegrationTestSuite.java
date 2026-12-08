package com.s4m.jee.school;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import com.s4m.jee.school.domain.Book;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.domain.Course;
import com.s4m.jee.school.domain.IntegrityAuditReport;
import com.s4m.jee.school.domain.Role;
import com.s4m.jee.school.domain.Room;
import com.s4m.jee.school.domain.Student;
import com.s4m.jee.school.persistence.DatabaseInitializer;
import com.s4m.jee.school.persistence.JdbcUserDao;
import com.s4m.jee.school.service.AuthService;
import com.s4m.jee.school.service.BookService;
import com.s4m.jee.school.service.BusinessException;
import com.s4m.jee.school.service.CourseService;
import com.s4m.jee.school.service.DashboardService;
import com.s4m.jee.school.service.EnrollmentService;
import com.s4m.jee.school.service.RoomService;
import com.s4m.jee.school.service.ServiceRegistry;
import com.s4m.jee.school.service.StudentService;

/**
 * End-to-end JDBC integration test suite verifying:
 * <ul>
 *   <li>student CRUD, quote handling, and SQL injection resistance,</li>
 *   <li>business rules for rooms, books, courses, enrollments, and authentication,</li>
 *   <li>real InnoDB cascade propagation ({@code ON UPDATE CASCADE}, {@code ON DELETE CASCADE},
 *       {@code ON DELETE SET NULL}) and live integrity audits.</li>
 * </ul>
 */
public class IntegrationTestSuite {

    /**
     * Creates the integration test runner.
     */
    public IntegrationTestSuite() {
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError("Integration test failed: " + message);
        }
    }

    /**
     * Runs all integration checks against the configured database and cleans up test data.
     *
     * @param args unused CLI arguments
     */
    public static void main(String[] args) {
        DatabaseInitializer.ensureSchemaAndSeed();

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String studentId = "TEST_" + suffix;
        String renamedStudentId = "TEST_REN_" + suffix;
        String quotedStudentId = studentId + "'quoted";
        String injectedNumber = "' OR student_number = '" + studentId + "' -- ";
        String name = "O'Neil_" + studentId;
        String address = "School Street; SELECT 1 --";
        int room1 = 987654;
        int room2 = 987655;
        int roomRenamed = 987656;
        String bookCallNumber = "TBOOK-" + suffix.toUpperCase();
        String bookCallNumberRenamed = "TBOOK2-" + suffix.toUpperCase();
        String courseCode = "TCRS-" + suffix.toUpperCase();
        String courseCodeRenamed = "TCRS2-" + suffix.toUpperCase();
        String testUser = "tuser_" + suffix.toLowerCase();

        RoomService roomService = ServiceRegistry.rooms();
        StudentService studentService = ServiceRegistry.students();
        BookService bookService = ServiceRegistry.books();
        CourseService courseService = ServiceRegistry.courses();
        EnrollmentService enrollmentService = ServiceRegistry.enrollments();
        AuthService authService = ServiceRegistry.auth();
        DashboardService dashboardService = ServiceRegistry.dashboard();

        try {
            // 1. Rooms setup
            roomService.createRoom(new Room(room1, null, new BigDecimal("400.00"), 1, "Test Building A"));
            roomService.createRoom(new Room(room2, null, new BigDecimal("450.00"), 2, "Test Building B"));

            // 2. Student CRUD, quote handling, and SQL injection resistance
            check(studentService.findByNumber(studentId).isEmpty(), "Student should not exist initially");
            studentService.createStudent(new Student(studentId, 0, name, 22, address));
            check(name.equals(studentService.findByNumber(studentId).orElseThrow().getName()), "Find created student");

            boolean duplicateBlocked = false;
            try {
                studentService.createStudent(new Student(studentId, 0, name, 22, address));
            } catch (BusinessException expected) {
                duplicateBlocked = true;
            }
            check(duplicateBlocked, "Duplicate student number must be rejected");
            check(studentService.findByNumber(injectedNumber).isEmpty(), "SQL injection lookup must return empty");
            check(studentService.searchAndSort(injectedNumber, null, "name", "asc").isEmpty(),
                    "SQL injection search must return empty");

            studentService.createStudent(new Student(quotedStudentId, room2, name, 22, address));
            check(studentService.findByNumber(quotedStudentId).orElseThrow().getRoomNumber() == room2,
                    "Student with apostrophe in primary key must work");
            studentService.deleteStudent(quotedStudentId);

            // 3. Room assignment, primary occupant sync, and ON UPDATE CASCADE on rooms.room_number
            roomService.assignStudent(room1, studentId);
            check(studentId.equals(roomService.findByNumber(room1).orElseThrow().getPrimaryStudentNumber()),
                    "Primary occupant must sync on assignment");

            CascadeReport roomRenameReport = roomService.updateRoom(room1,
                    new Room(roomRenamed, null, new BigDecimal("410.00"), 1, "Test Building A2"));
            check(roomRenameReport.getAffectedStudents() == 1, "Room rename cascade must affect 1 student");
            check(studentService.findByNumber(studentId).orElseThrow().getRoomNumber() == roomRenamed,
                    "Student must reference renamed room number");

            // 4. Book creation, exclusive borrowing, history, and call-number rename cascade
            bookService.createBook(new Book(bookCallNumber, null, "Test Book", "Test Author", null));
            bookService.borrowBook(bookCallNumber, studentId, LocalDate.now());
            boolean doubleBorrowBlocked = false;
            try {
                bookService.borrowBook(bookCallNumber, studentId, LocalDate.now());
            } catch (BusinessException expected) {
                doubleBorrowBlocked = true;
            }
            check(doubleBorrowBlocked, "Concurrent double borrow must be blocked");
            bookService.updateBook(bookCallNumber,
                    new Book(bookCallNumberRenamed, null, "Updated Test Book", "Test Author", null));
            check(bookService.findHistory(bookCallNumberRenamed).size() == 1,
                    "Book call-number rename must cascade to loan history");

            // 5. Course + Enrollment + duplicate prevention + course-code rename cascade
            courseService.createCourse(new Course(courseCode, "Test Course", 30, 4, 10, "Prof. Test"));
            enrollmentService.enrollStudent(courseCode, studentId, new BigDecimal("15.50"), null);
            boolean duplicateEnrollBlocked = false;
            try {
                enrollmentService.enrollStudent(courseCode, studentId, null, null);
            } catch (BusinessException expected) {
                duplicateEnrollBlocked = true;
            }
            check(duplicateEnrollBlocked, "Duplicate enrollment must be rejected");
            courseService.updateCourse(courseCode,
                    new Course(courseCodeRenamed, "Renamed Test Course", 32, 4, 10, "Prof. Test"));
            check(enrollmentService.findByKey(courseCodeRenamed, studentId).isPresent(),
                    "Course code rename must cascade to enrollments");

            // 6. Student rename cascade -> books + enrollments
            Student current = studentService.findByNumber(studentId).orElseThrow();
            current.setNumber(renamedStudentId);
            CascadeReport studentRename = studentService.updateStudent(studentId, current);
            check(studentRename.getAffectedBooks() == 1 && studentRename.getAffectedEnrollments() == 1,
                    "Student rename must cascade to book and enrollment");
            check(enrollmentService.findByKey(courseCodeRenamed, renamedStudentId).isPresent(),
                    "Enrollment must point to renamed student number");

            // 7. Student delete cascade -> book released, enrollment deleted (zero orphans)
            CascadeReport studentDelete = studentService.deleteStudent(renamedStudentId);
            check(studentDelete.getAffectedBooks() == 1 && studentDelete.getAffectedEnrollments() == 1,
                    "Student delete cascade report counts");
            check(bookService.findByCallNumber(bookCallNumberRenamed).orElseThrow().isAvailable(),
                    "Book must become available after borrower deletion");
            check(enrollmentService.findByKey(courseCodeRenamed, renamedStudentId).isEmpty(),
                    "Enrollment must be deleted in cascade without orphans");

            // 8. PBKDF2 authentication
            authService.createUser(testUser, "PassTest123!", "Test User", Role.USER);
            check(authService.authenticate(testUser, "PassTest123!").isPresent(), "Valid login must succeed");
            check(authService.authenticate(testUser, "WrongPass").isEmpty(), "Invalid login must fail");

            // 9. Live referential integrity audit
            IntegrityAuditReport audit = dashboardService.runIntegrityAudit();
            check(audit.isHealthy(), "Integrity audit must confirm 0 orphans and 0 over-capacity records");

            System.out.println("OK: all JDBC DAO, service, auth, and cascade integration tests passed.");
        } finally {
            try { studentService.deleteStudent(quotedStudentId); } catch (Exception ignored) {}
            try { studentService.deleteStudent(studentId); } catch (Exception ignored) {}
            try { studentService.deleteStudent(renamedStudentId); } catch (Exception ignored) {}
            try { bookService.deleteBook(bookCallNumber); } catch (Exception ignored) {}
            try { bookService.deleteBook(bookCallNumberRenamed); } catch (Exception ignored) {}
            try { courseService.deleteCourse(courseCode); } catch (Exception ignored) {}
            try { courseService.deleteCourse(courseCodeRenamed); } catch (Exception ignored) {}
            try { roomService.deleteRoom(room1); } catch (Exception ignored) {}
            try { roomService.deleteRoom(room2); } catch (Exception ignored) {}
            try { roomService.deleteRoom(roomRenamed); } catch (Exception ignored) {}
            try {
                new JdbcUserDao().findByUsername(testUser)
                        .ifPresent(u -> new JdbcUserDao().deleteById(u.getId()));
            } catch (Exception ignored) {}
        }
    }
}
