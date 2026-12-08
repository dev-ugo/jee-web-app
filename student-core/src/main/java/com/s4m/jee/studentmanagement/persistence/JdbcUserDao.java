package com.s4m.jee.studentmanagement.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.Role;
import com.s4m.jee.studentmanagement.domain.User;

/**
 * Implémentation JDBC de {@link UserRepository} pour l'authentification et l'administration des comptes.
 */
public class JdbcUserDao implements UserRepository {

    /**
     * Crée un DAO JDBC pour les utilisateurs.
     */
    public JdbcUserDao() {
    }

    @Override
    public Optional<User> findById(Integer id) {
        String sql = "SELECT id, username, password_hash, full_name, role, active, created_at "
                + "FROM utilisateur WHERE id = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de lire l'utilisateur.", ex, ex.getErrorCode());
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, password_hash, full_name, role, active, created_at "
                + "FROM utilisateur WHERE username = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de rechercher l'utilisateur.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT id, username, password_hash, full_name, role, active, created_at "
                + "FROM utilisateur ORDER BY role ASC, username ASC";
        List<User> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de lister les utilisateurs.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean create(User entity) {
        String sql = "INSERT INTO utilisateur (username, password_hash, full_name, role, active) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, entity.getUsername());
            ps.setString(2, entity.getPasswordHash());
            ps.setString(3, entity.getFullName());
            ps.setString(4, entity.getRole().name());
            ps.setBoolean(5, entity.isActive());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de créer le compte utilisateur.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean updateRole(int userId, Role role) {
        String sql = "UPDATE utilisateur SET role = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, role.name());
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de modifier le rôle.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean updateActive(int userId, boolean active) {
        String sql = "UPDATE utilisateur SET active = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de modifier l'état du compte.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int countActiveAdmins() {
        String sql = "SELECT COUNT(*) FROM utilisateur WHERE role = 'ADMIN' AND active = 1";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de compter les administrateurs.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM utilisateur WHERE id = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de supprimer le compte utilisateur.", ex, ex.getErrorCode());
        }
    }

    private static User mapRow(ResultSet rs) throws SQLException {
        Timestamp created = rs.getTimestamp("created_at");
        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("full_name"),
                Role.fromString(rs.getString("role")),
                rs.getBoolean("active"),
                created != null ? created.toLocalDateTime() : null);
    }
}
