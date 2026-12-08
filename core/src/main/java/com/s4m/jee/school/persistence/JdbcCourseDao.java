package com.s4m.jee.school.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Course;
import com.s4m.jee.school.domain.EnrollmentStatus;

/**
 * JDBC implementation of {@link CourseRepository}.
 */
public class JdbcCourseDao implements CourseRepository {

    /**
     * Creates a JDBC course DAO.
     */
    public JdbcCourseDao() {
    }

    @Override
    public Optional<Course> findById(String id) {
        String sql = "SELECT c.code, c.title, c.hours, c.credits, c.capacity, c.coordinator, "
                + "(SELECT COUNT(*) FROM enrollments e WHERE e.course_code = c.code AND e.status <> ?) AS enrolled "
                + "FROM courses c WHERE c.code = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, EnrollmentStatus.CANCELLED.name());
            ps.setString(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load course.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Course> findAll() {
        String sql = "SELECT c.code, c.title, c.hours, c.credits, c.capacity, c.coordinator, "
                + "(SELECT COUNT(*) FROM enrollments e WHERE e.course_code = c.code AND e.status <> ?) AS enrolled "
                + "FROM courses c ORDER BY c.code ASC";
        List<Course> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, EnrollmentStatus.CANCELLED.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to list courses.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean create(Course entity) {
        String sql = "INSERT INTO courses (code, title, hours, credits, capacity, coordinator) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, entity.getCode());
            ps.setString(2, entity.getTitle());
            ps.setInt(3, entity.getHours());
            ps.setInt(4, entity.getCredits());
            ps.setInt(5, entity.getCapacity());
            ps.setString(6, entity.getCoordinator());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create course.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean update(String originalCode, Course updated) {
        String sql = "UPDATE courses SET code = ?, title = ?, hours = ?, credits = ?, "
                + "capacity = ?, coordinator = ? WHERE code = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, updated.getCode());
            ps.setString(2, updated.getTitle());
            ps.setInt(3, updated.getHours());
            ps.setInt(4, updated.getCredits());
            ps.setInt(5, updated.getCapacity());
            ps.setString(6, updated.getCoordinator());
            ps.setString(7, originalCode);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update course.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int countActiveEnrollments(String code) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE course_code = ? AND status <> ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, code);
            ps.setString(2, EnrollmentStatus.CANCELLED.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count active course enrollments.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int countAllEnrollments(String code) {
        String sql = "SELECT COUNT(*) FROM enrollments WHERE course_code = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count course enrollments.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM courses WHERE code = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete course.", ex, ex.getErrorCode());
        }
    }

    private static Course mapRow(ResultSet rs) throws SQLException {
        Course course = new Course(
                rs.getString("code"),
                rs.getString("title"),
                rs.getInt("hours"),
                rs.getInt("credits"),
                rs.getInt("capacity"),
                rs.getString("coordinator"));
        course.setEnrolledCount(rs.getInt("enrolled"));
        return course;
    }
}
