package com.s4m.jee.studentmanagement.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.Inscrit;
import com.s4m.jee.studentmanagement.domain.UV;

/**
 * Implémentation JDBC de {@link UvRepository}.
 */
public class JdbcUvDao implements UvRepository {

    /**
     * Crée un DAO JDBC pour les Unités de Valeur.
     */
    public JdbcUvDao() {
    }

    @Override
    public Optional<UV> findById(String id) {
        String sql = "SELECT u.code, u.intitule, u.nbh, u.credits, u.capacite, u.coord, "
                + "(SELECT COUNT(*) FROM inscrit i WHERE i.code = u.code AND i.statut <> ?) AS enrolled "
                + "FROM uv u WHERE u.code = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, Inscrit.STATUS_ANNULE);
            ps.setString(2, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de consulter l'UV.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<UV> findAll() {
        String sql = "SELECT u.code, u.intitule, u.nbh, u.credits, u.capacite, u.coord, "
                + "(SELECT COUNT(*) FROM inscrit i WHERE i.code = u.code AND i.statut <> ?) AS enrolled "
                + "FROM uv u ORDER BY u.code ASC";
        List<UV> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, Inscrit.STATUS_ANNULE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de lister les UV.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean create(UV entity) {
        String sql = "INSERT INTO uv (code, intitule, nbh, credits, capacite, coord) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, entity.getCode());
            ps.setString(2, entity.getIntitule());
            ps.setInt(3, entity.getNbh());
            ps.setInt(4, entity.getCredits());
            ps.setInt(5, entity.getCapacite());
            ps.setString(6, entity.getCoord());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de créer l'UV.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean update(String originalCode, UV updated) {
        String sql = "UPDATE uv SET code = ?, intitule = ?, nbh = ?, credits = ?, capacite = ?, coord = ? WHERE code = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, updated.getCode());
            ps.setString(2, updated.getIntitule());
            ps.setInt(3, updated.getNbh());
            ps.setInt(4, updated.getCredits());
            ps.setInt(5, updated.getCapacite());
            ps.setString(6, updated.getCoord());
            ps.setString(7, originalCode);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de modifier l'UV.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int countActiveEnrollments(String code) {
        String sql = "SELECT COUNT(*) FROM inscrit WHERE code = ? AND statut <> ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, code);
            ps.setString(2, Inscrit.STATUS_ANNULE);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de compter les inscrits de l'UV.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int countAllEnrollments(String code) {
        String sql = "SELECT COUNT(*) FROM inscrit WHERE code = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de compter les inscriptions de l'UV.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean deleteById(String id) {
        String sql = "DELETE FROM uv WHERE code = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de supprimer l'UV.", ex, ex.getErrorCode());
        }
    }

    private static UV mapRow(ResultSet rs) throws SQLException {
        UV uv = new UV(
                rs.getString("code"),
                rs.getString("intitule"),
                rs.getInt("nbh"),
                rs.getInt("credits"),
                rs.getInt("capacite"),
                rs.getString("coord"));
        uv.setEnrolledCount(rs.getInt("enrolled"));
        return uv;
    }
}
