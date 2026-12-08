package com.s4m.jee.school.persistence;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import com.s4m.jee.school.domain.CascadeRule;
import com.s4m.jee.school.domain.CascadeType;
import com.s4m.jee.school.domain.DashboardStats;
import com.s4m.jee.school.domain.EnrollmentStatus;
import com.s4m.jee.school.domain.IntegrityAuditReport;

/**
 * Executes aggregated queries for the admin dashboard and real-time referential integrity audits.
 */
public class IntegrityAuditDao {

    /**
     * Creates an integrity audit and statistics DAO.
     */
    public IntegrityAuditDao() {
    }

    /**
     * Computes global counts and metrics across all tables.
     *
     * @return the aggregated dashboard statistics
     */
    public DashboardStats loadDashboardStats() {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = DatabaseConnection.openConnection()) {
            stats.setTotalStudents(queryInt(conn, "SELECT COUNT(*) FROM students"));
            stats.setHousedStudents(queryInt(conn, "SELECT COUNT(*) FROM students WHERE room_number IS NOT NULL"));
            stats.setTotalRooms(queryInt(conn, "SELECT COUNT(*) FROM rooms"));
            stats.setTotalRoomCapacity(queryInt(conn, "SELECT COALESCE(SUM(capacity), 0) FROM rooms"));
            stats.setOccupiedRooms(queryInt(conn,
                    "SELECT COUNT(DISTINCT room_number) FROM students WHERE room_number IS NOT NULL"));
            stats.setTotalBooks(queryInt(conn, "SELECT COUNT(*) FROM books"));
            stats.setBorrowedBooks(queryInt(conn, "SELECT COUNT(*) FROM books WHERE borrower_number IS NOT NULL"));
            stats.setTotalCourses(queryInt(conn, "SELECT COUNT(*) FROM courses"));
            stats.setTotalCourseCapacity(queryInt(conn, "SELECT COALESCE(SUM(capacity), 0) FROM courses"));
            stats.setTotalEnrollments(queryInt(conn, "SELECT COUNT(*) FROM enrollments"));
            stats.setPassedEnrollments(queryInt(conn,
                    "SELECT COUNT(*) FROM enrollments WHERE status = '" + EnrollmentStatus.PASSED.name() + "'"));
            stats.setAverageGrade(queryAverageGrade(conn));
            stats.setTotalUsers(queryInt(conn, "SELECT COUNT(*) FROM users"));
            stats.setAdminUsers(queryInt(conn, "SELECT COUNT(*) FROM users WHERE role = 'ADMIN'"));
            return stats;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load dashboard statistics.", ex, ex.getErrorCode());
        }
    }

    /**
     * Audits referential integrity and capacity constraints across the database.
     *
     * @return the live integrity audit report
     */
    public IntegrityAuditReport runIntegrityAudit() {
        try (Connection conn = DatabaseConnection.openConnection()) {
            int orphanStudentRooms = queryInt(conn,
                    "SELECT COUNT(*) FROM students s LEFT JOIN rooms r ON s.room_number = r.room_number "
                            + "WHERE s.room_number IS NOT NULL AND r.room_number IS NULL");
            int orphanBookBorrowers = queryInt(conn,
                    "SELECT COUNT(*) FROM books b LEFT JOIN students s ON b.borrower_number = s.student_number "
                            + "WHERE b.borrower_number IS NOT NULL AND s.student_number IS NULL");
            int orphanEnrollmentStudents = queryInt(conn,
                    "SELECT COUNT(*) FROM enrollments e LEFT JOIN students s ON e.student_number = s.student_number "
                            + "WHERE s.student_number IS NULL");
            int orphanEnrollmentCourses = queryInt(conn,
                    "SELECT COUNT(*) FROM enrollments e LEFT JOIN courses c ON e.course_code = c.code "
                            + "WHERE c.code IS NULL");
            int overCapacityRooms = queryInt(conn,
                    "SELECT COUNT(*) FROM rooms r "
                            + "WHERE (SELECT COUNT(*) FROM students s WHERE s.room_number = r.room_number) > r.capacity");
            int overCapacityCourses = queryInt(conn,
                    "SELECT COUNT(*) FROM courses c "
                            + "WHERE (SELECT COUNT(*) FROM enrollments e WHERE e.course_code = c.code "
                            + "AND e.status <> '" + EnrollmentStatus.CANCELLED.name() + "') > c.capacity");
            return new IntegrityAuditReport(
                    orphanStudentRooms,
                    orphanBookBorrowers,
                    orphanEnrollmentStudents,
                    orphanEnrollmentCourses,
                    overCapacityRooms,
                    overCapacityCourses,
                    getConfiguredCascadeRules());
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to run referential integrity audit.", ex, ex.getErrorCode());
        }
    }

    /**
     * Returns the documented SQL and business-layer cascade rules configured in the schema.
     *
     * @return immutable list of configured cascade rules
     */
    public static List<CascadeRule> getConfiguredCascadeRules() {
        return List.of(
                new CascadeRule(
                        "Room (rooms.room_number)",
                        "Student (students.room_number)",
                        "fk_students_room",
                        "ON UPDATE CASCADE",
                        "ON DELETE SET NULL",
                        CascadeType.MERGE,
                        "Renaming a room number automatically updates all assigned students; deleting a room unassigns its occupants without deleting them."),
                new CascadeRule(
                        "Student (students.student_number)",
                        "Book (books.borrower_number)",
                        "fk_books_student",
                        "ON UPDATE CASCADE",
                        "ON DELETE SET NULL",
                        CascadeType.SET_NULL,
                        "Renaming a student number updates their active loans; deleting a student automatically returns their books and closes open loan history."),
                new CascadeRule(
                        "Book (books.call_number)",
                        "BookLoan (book_loans.book_call_number)",
                        "fk_book_loans_book",
                        "ON UPDATE CASCADE",
                        "ON DELETE CASCADE",
                        CascadeType.ALL,
                        "Renaming a book call number updates its entire loan history; deleting the book removes its loan history with zero orphans."),
                new CascadeRule(
                        "Student (students.student_number)",
                        "Enrollment (enrollments.student_number)",
                        "fk_enrollments_student",
                        "ON UPDATE CASCADE",
                        "ON DELETE CASCADE",
                        CascadeType.ORPHAN_REMOVAL,
                        "Renaming a student propagates to all course enrollments; deleting a student removes all of their enrollments."),
                new CascadeRule(
                        "Course (courses.code)",
                        "Enrollment (enrollments.course_code)",
                        "fk_enrollments_course",
                        "ON UPDATE CASCADE",
                        "ON DELETE CASCADE",
                        CascadeType.ALL,
                        "Renaming a course code propagates to all enrolled students; deleting a course removes its enrollments with zero orphans."));
    }

    private static int queryInt(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = DatabaseConnection.prepare(conn, sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static BigDecimal queryAverageGrade(Connection conn) throws SQLException {
        String sql = "SELECT AVG(grade) FROM enrollments WHERE grade IS NOT NULL AND status <> ?";
        try (PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, EnrollmentStatus.CANCELLED.name());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal avg = rs.getBigDecimal(1);
                    return avg != null ? avg.setScale(2, RoundingMode.HALF_UP) : null;
                }
                return null;
            }
        }
    }
}
