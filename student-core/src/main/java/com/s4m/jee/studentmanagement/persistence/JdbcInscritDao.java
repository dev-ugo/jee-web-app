package com.s4m.jee.studentmanagement.persistence;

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
import com.s4m.jee.studentmanagement.domain.Inscrit;

/**
 * Implémentation JDBC de {@link InscritRepository}.
 */
public class JdbcInscritDao implements InscritRepository {

    /**
     * Crée un DAO JDBC pour les inscriptions aux UV.
     */
    public JdbcInscritDao() {
    }

    @Override
    public Optional<Inscrit> findByKey(String uvCode, String studentNumber) {
        String sql = "SELECT i.code, i.eleve_num, i.note, i.statut, i.date_inscription, "
                + "e.nom AS student_name, u.intitule AS uv_intitule "
                + "FROM inscrit i "
                + "JOIN eleve e ON i.eleve_num = e.num "
                + "JOIN uv u ON i.code = u.code "
                + "WHERE i.code = ? AND i.eleve_num = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, uvCode);
            ps.setString(2, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de consulter l'inscription.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Inscrit> findFiltered(String uvCode, String studentNumber, String statut) {
        StringBuilder sql = new StringBuilder(
                "SELECT i.code, i.eleve_num, i.note, i.statut, i.date_inscription, "
                + "e.nom AS student_name, u.intitule AS uv_intitule "
                + "FROM inscrit i "
                + "JOIN eleve e ON i.eleve_num = e.num "
                + "JOIN uv u ON i.code = u.code WHERE 1=1");
        List<String> params = new ArrayList<>();
        if (uvCode != null && !uvCode.isBlank()) {
            sql.append(" AND i.code = ?");
            params.add(uvCode.trim());
        }
        if (studentNumber != null && !studentNumber.isBlank()) {
            sql.append(" AND i.eleve_num = ?");
            params.add(studentNumber.trim());
        }
        if (statut != null && !statut.isBlank()) {
            sql.append(" AND i.statut = ?");
            params.add(statut.trim());
        }
        sql.append(" ORDER BY i.code ASC, e.nom ASC");

        List<Inscrit> list = new ArrayList<>();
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
            throw new DataAccessException("Impossible de lister les inscriptions.", ex, ex.getErrorCode());
        }
    }

    @Override
    public List<Inscrit> findByStudent(String studentNumber) {
        return findFiltered(null, studentNumber, null);
    }

    @Override
    public List<Inscrit> findByUv(String uvCode) {
        return findFiltered(uvCode, null, null);
    }

    @Override
    public boolean create(Inscrit inscrit) {
        String sql = "INSERT INTO inscrit (code, eleve_num, note, statut, date_inscription) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, inscrit.getCode());
            ps.setString(2, inscrit.getStudentNumber());
            if (inscrit.getNote() == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setBigDecimal(3, inscrit.getNote());
            }
            ps.setString(4, inscrit.getStatut());
            ps.setDate(5, Date.valueOf(inscrit.getDateInscription()));
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible d'enregistrer l'inscription.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean updateGradeAndStatus(String uvCode, String studentNumber, BigDecimal note, String statut) {
        String sql = "UPDATE inscrit SET note = ?, statut = ? WHERE code = ? AND eleve_num = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            if (note == null) {
                ps.setNull(1, Types.DECIMAL);
            } else {
                ps.setBigDecimal(1, note);
            }
            ps.setString(2, statut);
            ps.setString(3, uvCode);
            ps.setString(4, studentNumber);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de modifier l'inscription.", ex, ex.getErrorCode());
        }
    }

    @Override
    public boolean delete(String uvCode, String studentNumber) {
        String sql = "DELETE FROM inscrit WHERE code = ? AND eleve_num = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, uvCode);
            ps.setString(2, studentNumber);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de supprimer l'inscription.", ex, ex.getErrorCode());
        }
    }

    @Override
    public int countByStudent(String studentNumber) {
        String sql = "SELECT COUNT(*) FROM inscrit WHERE eleve_num = ?";
        try (Connection conn = DatabaseConnection.openConnection();
             PreparedStatement ps = DatabaseConnection.prepare(conn, sql)) {
            ps.setString(1, studentNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new DataAccessException("Impossible de compter les inscriptions de l'élève.", ex, ex.getErrorCode());
        }
    }

    private static Inscrit mapRow(ResultSet rs) throws SQLException {
        String studentNum = rs.getString("eleve_num");
        int parsedNum = 0;
        if (studentNum != null) {
            try {
                parsedNum = Integer.parseInt(studentNum.trim());
            } catch (NumberFormatException ignored) {
                parsedNum = 0;
            }
        }
        Date dateIns = rs.getDate("date_inscription");
        Inscrit inscrit = new Inscrit(
                rs.getString("code"),
                parsedNum,
                studentNum,
                rs.getBigDecimal("note"),
                rs.getString("statut"),
                dateIns != null ? dateIns.toLocalDate() : null);
        inscrit.setStudentName(rs.getString("student_name"));
        inscrit.setUvIntitule(rs.getString("uv_intitule"));
        return inscrit;
    }
}
