package com.s4m.jee.school.persistence;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Enrollment;
import com.s4m.jee.school.domain.EnrollmentStatus;

/**
 * JDBC implementation of {@link EnrollmentRepository}.
 */
public class JdbcEnrollmentDao implements EnrollmentRepository {

    /**
     * Creates a JDBC enrollment DAO.
     */
    public JdbcEnrollmentDao() {
    }

    @Override
    public Optional<Enrollment> findByKey(String courseCode, String studentNumber) {
        String sql = "SELECT e.course_code, e.student_number, e.grade, e.status, e.enrolled_at, "
                + "s.full_name AS student_name, c.title AS course_title "
                + "FROM enrollments e "
                + "JOIN students s ON e.student_number = s.student_number "
                + "JOIN courses c ON e.course_code = c.code "
                + "WHERE e.course_code = ? AND e.student_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, courseCode);
            ps.setString(2, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load enrollment.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Enrollment> findFiltered(String courseCode, String studentNumber, EnrollmentStatus status) {
        StringBuilder sql = new StringBuilder(
                "SELECT e.course_code, e.student_number, e.grade, e.status, e.enrolled_at, "
                + "s.full_name AS student_name, c.title AS course_title "
                + "FROM enrollments e "
                + "JOIN students s ON e.student_number = s.student_number "
                + "JOIN courses c ON e.course_code = c.code WHERE 1=1");
        List<String> params = new ArrayList<>();
        if (courseCode != null && !courseCode.isBlank()) {
            sql.append(" AND e.course_code = ?");
            params.add(courseCode.trim());
        }
        if (studentNumber != null && !studentNumber.isBlank()) {
            sql.append(" AND e.student_number = ?");
            params.add(studentNumber.trim());
        }
        if (status != null) {
            sql.append(" AND e.status = ?");
            params.add(status.name());
        }
        sql.append(" ORDER BY e.course_code ASC, s.full_name ASC");

        List<Enrollment> list = new ArrayList<>();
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
            throw new DataAccessException("Failed to list enrollments.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Enrollment> findByStudent(String studentNumber) {
        return findFiltered(null, studentNumber, null);
    }

    @Override
    public List<Enrollment> findByCourse(String courseCode) {
        return findFiltered(courseCode, null, null);
    }

    @Override
    public boolean create(Enrollment enrollment) {
        String sql = "INSERT INTO enrollments (course_code, student_number, grade, status, enrolled_at) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, enrollment.getCourseCode());
            ps.setString(2, enrollment.getStudentNumber());
            if (enrollment.getGrade() == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setBigDecimal(3, enrollment.getGrade());
            }
            ps.setString(4, enrollment.getStatus().name());
            ps.setDate(5, Date.valueOf(enrollment.getEnrolledAt()));
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create enrollment.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean updateGradeAndStatus(String courseCode, String studentNumber,
            BigDecimal grade, EnrollmentStatus status) {
        String sql = "UPDATE enrollments SET grade = ?, status = ? WHERE course_code = ? AND student_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            if (grade == null) {
                ps.setNull(1, Types.DECIMAL);
            } else {
                ps.setBigDecimal(1, grade);
            }
            ps.setString(2, status.name());
            ps.setString(3, courseCode);
            ps.setString(4, studentNumber);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update enrollment.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean delete(String courseCode, String studentNumber) {
        String sql = "DELETE FROM enrollments WHERE course_code = ? AND student_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, courseCode);
            ps.setString(2, studentNumber);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete enrollment.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int countByStudent(String studentNumber) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE student_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count student enrollments.", ex, ex.getErrorCode());
        }
    }

    private static Enrollment mapRow(ResultSet rs) throws SQLException {
        Date enrolledAt = rs.getDate("enrolled_at");
        EnrollmentStatus status = EnrollmentStatus.parse(rs.getString("status"));
        Enrollment enrollment = new Enrollment(
                rs.getString("course_code"),
                rs.getString("student_number"),
                rs.getBigDecimal("grade"),
                status != null ? status : EnrollmentStatus.ENROLLED,
                enrolledAt != null ? enrolledAt.toLocalDate() : null);
        enrollment.setStudentName(rs.getString("student_name"));
        enrollment.setCourseTitle(rs.getString("course_title"));
        return enrollment;
    }
}
