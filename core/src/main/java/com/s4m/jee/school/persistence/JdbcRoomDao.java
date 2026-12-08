package com.s4m.jee.school.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Room;

/**
 * JDBC implementation of {@link RoomRepository} computing live room occupancy.
 */
public class JdbcRoomDao implements RoomRepository {

    /**
     * Creates a JDBC room DAO.
     */
    public JdbcRoomDao() {
    }

    @Override
    public Optional<Room> findById(Integer id) {
        String sql = "SELECT r.room_number, r.primary_student_number, r.monthly_rent, r.capacity, r.building, "
                + "(SELECT COUNT(*) FROM students s WHERE s.room_number = r.room_number) AS occupants "
                + "FROM rooms r WHERE r.room_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to load room.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Room> findAll() {
        String sql = "SELECT r.room_number, r.primary_student_number, r.monthly_rent, r.capacity, r.building, "
                + "(SELECT COUNT(*) FROM students s WHERE s.room_number = r.room_number) AS occupants "
                + "FROM rooms r ORDER BY r.room_number ASC";
        List<Room> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to list rooms.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean create(Room entity) {
        String sql = "INSERT INTO rooms (room_number, primary_student_number, monthly_rent, capacity, building) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, entity.getRoomNumber());
            if (entity.getPrimaryStudentNumber() == null || entity.getPrimaryStudentNumber().isBlank()) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, entity.getPrimaryStudentNumber());
            }
            ps.setBigDecimal(3, entity.getMonthlyRent());
            ps.setInt(4, entity.getCapacity());
            ps.setString(5, entity.getBuilding());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to create room.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean update(int originalRoomNumber, Room updated) {
        String sql = "UPDATE rooms SET room_number = ?, monthly_rent = ?, capacity = ?, building = ? "
                + "WHERE room_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, updated.getRoomNumber());
            ps.setBigDecimal(2, updated.getMonthlyRent());
            ps.setInt(3, updated.getCapacity());
            ps.setString(4, updated.getBuilding());
            ps.setInt(5, originalRoomNumber);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to update room.", ex, ex.getErrorCode());
        }
    }

    @Override
    public void syncPrimaryOccupant(int roomNumber, String primaryStudentNumber) {
        String sql = "UPDATE rooms SET primary_student_number = ? WHERE room_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            if (primaryStudentNumber == null || primaryStudentNumber.isBlank()) {
                ps.setNull(1, Types.VARCHAR);
            } else {
                ps.setString(1, primaryStudentNumber);
            }
            ps.setInt(2, roomNumber);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to synchronize primary room occupant.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM rooms WHERE room_number = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Failed to delete room.", ex, ex.getErrorCode());
        }
    }

    private static Room mapRow(ResultSet rs) throws SQLException {
        Room room = new Room(
                rs.getInt("room_number"),
                rs.getString("primary_student_number"),
                rs.getBigDecimal("monthly_rent"),
                rs.getInt("capacity"),
                rs.getString("building"));
        room.setOccupantsCount(rs.getInt("occupants"));
        return room;
    }
}
