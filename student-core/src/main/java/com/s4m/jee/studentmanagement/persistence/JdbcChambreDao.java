package com.s4m.jee.studentmanagement.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.Chambre;

/**
 * Implémentation JDBC de {@link ChambreRepository} calculant dynamiquement l'occupation de chaque chambre.
 */
public class JdbcChambreDao implements ChambreRepository {

    /**
     * Crée un DAO JDBC pour les chambres.
     */
    public JdbcChambreDao() {
    }

    @Override
    public Optional<Chambre> findById(Integer id) {
        String sql = "SELECT c.no, c.num, c.prix, c.capacite, c.batiment, "
                + "(SELECT COUNT(*) FROM eleve e WHERE e.no = c.no) AS occupants "
                + "FROM chambre c WHERE c.no = ?";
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
            throw new DataAccessException("Impossible de consulter la chambre.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Chambre> findAll() {
        String sql = "SELECT c.no, c.num, c.prix, c.capacite, c.batiment, "
                + "(SELECT COUNT(*) FROM eleve e WHERE e.no = c.no) AS occupants "
                + "FROM chambre c ORDER BY c.no ASC";
        List<Chambre> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de lister les chambres.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean create(Chambre entity) {
        String sql = "INSERT INTO chambre (no, num, prix, capacite, batiment) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, entity.getNo());
            if (entity.getStudentNumber() == null || entity.getStudentNumber().isBlank()) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, entity.getStudentNumber());
            }
            ps.setBigDecimal(3, entity.getPrix());
            ps.setInt(4, entity.getCapacite());
            ps.setString(5, entity.getBatiment());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de créer la chambre.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean update(int originalNo, Chambre updated) {
        String sql = "UPDATE chambre SET no = ?, prix = ?, capacite = ?, batiment = ? WHERE no = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, updated.getNo());
            ps.setBigDecimal(2, updated.getPrix());
            ps.setInt(3, updated.getCapacite());
            ps.setString(4, updated.getBatiment());
            ps.setInt(5, originalNo);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de modifier la chambre.", ex, ex.getErrorCode());
        }
    }

    @Override
    public void syncPrimaryOccupant(int roomNo, String primaryStudentNumber) {
        String sql = "UPDATE chambre SET num = ? WHERE no = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            if (primaryStudentNumber == null || primaryStudentNumber.isBlank()) {
                ps.setNull(1, Types.VARCHAR);
            } else {
                ps.setString(1, primaryStudentNumber);
            }
            ps.setInt(2, roomNo);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de synchroniser l'occupant principal.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean deleteById(Integer id) {
        String sql = "DELETE FROM chambre WHERE no = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de supprimer la chambre.", ex, ex.getErrorCode());
        }
    }

    private static Chambre mapRow(ResultSet rs) throws SQLException {
        String studentNum = rs.getString("num");
        Integer parsedNum = parseOptionalInt(studentNum);
        Chambre chambre = new Chambre(
                rs.getInt("no"),
                parsedNum,
                studentNum,
                rs.getBigDecimal("prix"),
                rs.getInt("capacite"),
                rs.getString("batiment"));
        chambre.setOccupantsCount(rs.getInt("occupants"));
        return chambre;
    }

    private static Integer parseOptionalInt(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
