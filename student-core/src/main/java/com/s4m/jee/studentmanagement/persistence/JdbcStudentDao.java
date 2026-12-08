package com.s4m.jee.studentmanagement.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.Student;

/**
 * Implémentation JDBC de {@link StudentRepository} utilisant des requêtes paramétrées
 * et des connexions dédiées.
 */
public class JdbcStudentDao implements StudentRepository {

    /**
     * Crée un DAO JDBC pour les élèves.
     */
    public JdbcStudentDao() {
    }

    @Override
    public Optional<Student> findById(String id) {
        String sql = "SELECT num, no, nom, age, adresse FROM eleve WHERE num = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de lire l'élève.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Student> findAll() {
        return searchAndSort(null, null, "num", "asc");
    }

    @Override
    public List<Student> searchAndSort(String keyword, Integer roomFilter, String sortBy, String sortDir) {
        StringBuilder sql = new StringBuilder("SELECT num, no, nom, age, adresse FROM eleve WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (num LIKE ? OR nom LIKE ? OR adresse LIKE ?)");
            String pattern = "%" + keyword.trim() + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }
        if (roomFilter != null) {
            if (roomFilter < 0) {
                sql.append(" AND no IS NULL");
            } else {
                sql.append(" AND no = ?");
                params.add(roomFilter);
            }
        }

        // Liste blanche stricte des colonnes et directions de tri (prévention injection SQL)
        String orderColumn = switch (sortBy == null ? "" : sortBy.toLowerCase()) {
            case "nom" -> "nom";
            case "age" -> "age";
            case "no" -> "no";
            default -> "num";
        };
        String direction = "desc".equalsIgnoreCase(sortDir) ? "DESC" : "ASC";
        sql.append(" ORDER BY ").append(orderColumn).append(" ").append(direction);

        List<Student> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer intVal) {
                    ps.setInt(i + 1, intVal);
                } else {
                    ps.setString(i + 1, String.valueOf(p));
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de rechercher les élèves.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Student> findByRoomNumber(int roomNumber) {
        String sql = "SELECT num, no, nom, age, adresse FROM eleve WHERE no = ? ORDER BY nom ASC";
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
            throw new DataAccessException("Impossible de lister les occupants de la chambre.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Student> findUnassigned() {
        String sql = "SELECT num, no, nom, age, adresse FROM eleve WHERE no IS NULL ORDER BY nom ASC";
        List<Student> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de lister les élèves sans chambre.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean create(Student entity) {
        String sql = "INSERT INTO eleve (num, no, nom, age, adresse) VALUES (?, ?, ?, ?, ?)";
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
            throw new DataAccessException("Impossible d'ajouter l'élève.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean update(String originalNumber, Student updated) {
        String sql = "UPDATE eleve SET num = ?, no = ?, nom = ?, age = ?, adresse = ? WHERE num = ?";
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
            throw new DataAccessException("Impossible de modifier l'élève.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean updateRoom(String studentNumber, Integer roomNumber) {
        String sql = "UPDATE eleve SET no = ? WHERE num = ?";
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
            throw new DataAccessException("Impossible de mettre à jour la chambre de l'élève.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int countByRoomNumber(int roomNumber) {
        String sql = "SELECT COUNT(*) FROM eleve WHERE no = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, roomNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de compter les occupants.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM eleve WHERE num = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de supprimer l'élève.", ex, ex.getErrorCode());
        }
    }

    private static Student mapRow(ResultSet rs) throws SQLException {
        int roomNo = rs.getInt("no");
        if (rs.wasNull()) {
            roomNo = 0;
        }
        return new Student(
                rs.getString("num"),
                roomNo,
                rs.getString("nom"),
                rs.getInt("age"),
                rs.getString("adresse"));
    }
}
