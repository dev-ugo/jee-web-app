package com.s4m.jee.school.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Student;

/**
 * JDBC implementation of {@link StudentRepository} using parameterized queries.
 */
public class JdbcStudentDao implements StudentRepository {

    /**
     * Creates a JDBC student DAO.
     */
    public JdbcStudentDao() {
    }

    @Override
    public Optional<Student> findById(String id) {
        String sql = "SELECT student_number, room_number, full_name, age, address "
                + "FROM students WHERE student_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load student.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Student> findAll() {
        return searchAndSort(null, null, "number", "asc");
    }

    @Override
    public List<Student> searchAndSort(String keyword, Integer roomFilter, String sortBy, String sortDir) {
        StringBuilder sql = new StringBuilder(
                "SELECT student_number, room_number, full_name, age, address FROM students WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (student_number LIKE ? OR full_name LIKE ? OR address LIKE ?)");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (roomFilter != null) {
            if (roomFilter < 0) {
                sql.append(" AND room_number IS NULL");
            } else {
                sql.append(" AND room_number = ?");
                params.add(roomFilter);
            }
        }

        // Strict allowlist for ORDER BY column and direction to prevent SQL injection.
        String orderColumn = switch (sortBy == null ? "" : sortBy.toLowerCase()) {
            case "name" -> "full_name";
            case "age" -> "age";
            case "room" -> "room_number";
            default -> "student_number";
        };
        String direction = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(orderColumn).append(" ").append(direction);

        List<Student> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object param = params.get(i);
                if (param instanceof Integer intVal) {
                    ps.setInt(i + 1, intVal);
                } else {
                    ps.setString(i + 1, String.valueOf(param));
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to search students.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Student> findByRoomNumber(int roomNumber) {
        String sql = "SELECT student_number, room_number, full_name, age, address "
                + "FROM students WHERE room_number = ? ORDER BY full_name ASC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, roomNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load room occupants.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Student> findUnassigned() {
        String sql = "SELECT student_number, room_number, full_name, age, address "
                + "FROM students WHERE room_number IS NULL ORDER BY full_name ASC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load unassigned students.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean create(Student entity) {
        String sql = "INSERT INTO students (student_number, room_number, full_name, age, address) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, entity.getNumber());
            if (entity.getRoomNumber() <= 0) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, entity.getRoomNumber());
            }
            ps.setString(3, entity.getName());
            ps.setInt(4, entity.getAge());
            ps.setString(5, entity.getAddress());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create student.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean update(String originalNumber, Student updated) {
        String sql = "UPDATE students SET student_number = ?, room_number = ?, full_name = ?, "
                + "age = ?, address = ? WHERE student_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, updated.getNumber());
            if (updated.getRoomNumber() <= 0) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, updated.getRoomNumber());
            }
            ps.setString(3, updated.getName());
            ps.setInt(4, updated.getAge());
            ps.setString(5, updated.getAddress());
            ps.setString(6, originalNumber);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update student.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean updateRoom(String studentNumber, Integer roomNumber) {
        String sql = "UPDATE students SET room_number = ? WHERE student_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            if (roomNumber == null || roomNumber <= 0) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, roomNumber);
            }
            ps.setString(2, studentNumber);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update student room.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int countByRoomNumber(int roomNumber) {
        String sql = "SELECT COUNT(*) FROM students WHERE room_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, roomNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to count room occupants.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM students WHERE student_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete student.", ex, ex.getErrorCode());
        }
    }

    private static Student mapRow(ResultSet rs) throws SQLException {
        int roomNumber = rs.getInt("room_number");
        if (rs.wasNull()) {
            roomNumber = 0;
        }
        return new Student(
                rs.getString("student_number"),
                roomNumber,
                rs.getString("full_name"),
                rs.getInt("age"),
                rs.getString("address"));
    }
}
