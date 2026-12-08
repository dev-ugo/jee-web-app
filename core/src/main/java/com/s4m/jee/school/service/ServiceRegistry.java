package com.s4m.jee.school.service;

import com.s4m.jee.school.persistence.BookRepository;
import com.s4m.jee.school.persistence.CourseRepository;
import com.s4m.jee.school.persistence.EnrollmentRepository;
import com.s4m.jee.school.persistence.IntegrityAuditDao;
import com.s4m.jee.school.persistence.JdbcBookDao;
import com.s4m.jee.school.persistence.JdbcCourseDao;
import com.s4m.jee.school.persistence.JdbcEnrollmentDao;
import com.s4m.jee.school.persistence.JdbcRoomDao;
import com.s4m.jee.school.persistence.JdbcStudentDao;
import com.s4m.jee.school.persistence.JdbcUserDao;
import com.s4m.jee.school.persistence.RoomRepository;
import com.s4m.jee.school.persistence.StudentRepository;
import com.s4m.jee.school.persistence.UserRepository;

/**
 * Wires concrete JDBC repositories into business services and exposes them through their interfaces
 * so the web layer remains decoupled from persistence implementations.
 */
public final class ServiceRegistry {

    private static final StudentRepository STUDENT_REPO = new JdbcStudentDao();
    private static final RoomRepository ROOM_REPO = new JdbcRoomDao();
    private static final BookRepository BOOK_REPO = new JdbcBookDao();
    private static final CourseRepository COURSE_REPO = new JdbcCourseDao();
    private static final EnrollmentRepository ENROLLMENT_REPO = new JdbcEnrollmentDao();
    private static final UserRepository USER_REPO = new JdbcUserDao();
    private static final IntegrityAuditDao AUDIT_DAO = new IntegrityAuditDao();

    private static final StudentService STUDENT_SERVICE =
            new StudentServiceImpl(STUDENT_REPO, ROOM_REPO, BOOK_REPO, ENROLLMENT_REPO);
    private static final RoomService ROOM_SERVICE =
            new RoomServiceImpl(ROOM_REPO, STUDENT_REPO);
    private static final BookService BOOK_SERVICE =
            new BookServiceImpl(BOOK_REPO, STUDENT_REPO);
    private static final CourseService COURSE_SERVICE =
            new CourseServiceImpl(COURSE_REPO, ENROLLMENT_REPO);
    private static final EnrollmentService ENROLLMENT_SERVICE =
            new EnrollmentServiceImpl(ENROLLMENT_REPO, STUDENT_REPO, COURSE_REPO);
    private static final AuthService AUTH_SERVICE =
            new AuthServiceImpl(USER_REPO);
    private static final DashboardService DASHBOARD_SERVICE =
            new DashboardServiceImpl(AUDIT_DAO, STUDENT_REPO, ROOM_REPO, BOOK_REPO, COURSE_REPO, ENROLLMENT_REPO);

    private ServiceRegistry() {
    }

    /**
     * Returns the student service instance.
     *
     * @return the {@link StudentService} instance
     */
    public static StudentService students() {
        return STUDENT_SERVICE;
    }

    /**
     * Returns the room service instance.
     *
     * @return the {@link RoomService} instance
     */
    public static RoomService rooms() {
        return ROOM_SERVICE;
    }

    /**
     * Returns the book service instance.
     *
     * @return the {@link BookService} instance
     */
    public static BookService books() {
        return BOOK_SERVICE;
    }

    /**
     * Returns the course service instance.
     *
     * @return the {@link CourseService} instance
     */
    public static CourseService courses() {
        return COURSE_SERVICE;
    }

    /**
     * Returns the enrollment service instance.
     *
     * @return the {@link EnrollmentService} instance
     */
    public static EnrollmentService enrollments() {
        return ENROLLMENT_SERVICE;
    }

    /**
     * Returns the authentication service instance.
     *
     * @return the {@link AuthService} instance
     */
    public static AuthService auth() {
        return AUTH_SERVICE;
    }

    /**
     * Returns the dashboard and CSV export service instance.
     *
     * @return the {@link DashboardService} instance
     */
    public static DashboardService dashboard() {
        return DASHBOARD_SERVICE;
    }
}
