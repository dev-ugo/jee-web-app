package com.s4m.jee.studentmanagement.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import com.s4m.jee.studentmanagement.domain.Role;
import com.s4m.jee.studentmanagement.security.PasswordHasher;

/**
 * Initialise de manière idempotente le schéma complet de la base de données et les comptes
 * par défaut ({@code admin} et {@code user}) au démarrage de l'application.
 * <p>
 * Permet de faire évoluer sans perte de données une base existante contenant uniquement
 * la table historique {@code eleve}.
 * </p>
 */
public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    /**
     * Crée les tables manquantes, vérifie les contraintes de cascade et initialise les comptes
     * par défaut si la table {@code utilisateur} est vide.
     */
    public static void ensureSchemaAndSeed() {
        try (Connection conn = DatabaseConnection.openConnection();
             Statement stmt = conn.createStatement()) {
            stmt.setQueryTimeout(15);

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS chambre ("
                    + "no INT NOT NULL PRIMARY KEY,"
                    + "num VARCHAR(255) NULL,"
                    + "prix DECIMAL(10,2) NOT NULL DEFAULT 0.00,"
                    + "capacite INT NOT NULL DEFAULT 1,"
                    + "batiment VARCHAR(100) NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS eleve ("
                    + "num VARCHAR(255) NOT NULL PRIMARY KEY,"
                    + "no INT NULL,"
                    + "nom VARCHAR(255) NOT NULL,"
                    + "age INT NOT NULL,"
                    + "adresse VARCHAR(1000),"
                    + "CONSTRAINT fk_eleve_chambre FOREIGN KEY (no) REFERENCES chambre(no) "
                    + "ON UPDATE CASCADE ON DELETE SET NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS livre ("
                    + "cote VARCHAR(100) NOT NULL PRIMARY KEY,"
                    + "eleve_num VARCHAR(255) NULL,"
                    + "titre VARCHAR(255) NOT NULL,"
                    + "auteur VARCHAR(255) NULL,"
                    + "datepret DATE NULL,"
                    + "CONSTRAINT fk_livre_eleve FOREIGN KEY (eleve_num) REFERENCES eleve(num) "
                    + "ON UPDATE CASCADE ON DELETE SET NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS livre_historique ("
                    + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                    + "cote VARCHAR(100) NOT NULL,"
                    + "eleve_num VARCHAR(255) NULL,"
                    + "eleve_nom_snapshot VARCHAR(255) NULL,"
                    + "date_emprunt DATE NOT NULL,"
                    + "date_retour DATE NULL,"
                    + "CONSTRAINT fk_hist_livre FOREIGN KEY (cote) REFERENCES livre(cote) "
                    + "ON UPDATE CASCADE ON DELETE CASCADE,"
                    + "CONSTRAINT fk_hist_eleve FOREIGN KEY (eleve_num) REFERENCES eleve(num) "
                    + "ON UPDATE CASCADE ON DELETE SET NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS uv ("
                    + "code VARCHAR(50) NOT NULL PRIMARY KEY,"
                    + "intitule VARCHAR(255) NOT NULL,"
                    + "nbh INT NOT NULL DEFAULT 30,"
                    + "credits INT NOT NULL DEFAULT 3,"
                    + "capacite INT NOT NULL DEFAULT 30,"
                    + "coord VARCHAR(255) NOT NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS inscrit ("
                    + "code VARCHAR(50) NOT NULL,"
                    + "eleve_num VARCHAR(255) NOT NULL,"
                    + "note DECIMAL(4,2) NULL,"
                    + "statut VARCHAR(30) NOT NULL DEFAULT 'INSCRIT',"
                    + "date_inscription DATE NOT NULL,"
                    + "PRIMARY KEY (code, eleve_num),"
                    + "CONSTRAINT fk_inscrit_uv FOREIGN KEY (code) REFERENCES uv(code) "
                    + "ON UPDATE CASCADE ON DELETE CASCADE,"
                    + "CONSTRAINT fk_inscrit_eleve FOREIGN KEY (eleve_num) REFERENCES eleve(num) "
                    + "ON UPDATE CASCADE ON DELETE CASCADE"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS utilisateur ("
                    + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                    + "username VARCHAR(100) NOT NULL UNIQUE,"
                    + "password_hash VARCHAR(255) NOT NULL,"
                    + "full_name VARCHAR(255) NOT NULL,"
                    + "role VARCHAR(20) NOT NULL DEFAULT 'USER',"
                    + "active TINYINT(1) NOT NULL DEFAULT 1,"
                    + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            seedDefaultUsers(conn);
        } catch (SQLException ex) {
            System.err.println("Initialisation automatique de la base ignoree : " + ex.getMessage());
        }
    }

    private static void seedDefaultUsers(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM utilisateur";
        try (PreparedStatement ps = DatabaseConnection.prepare(conn, countSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }
        String adminPassword = resolveEnvOrDefault("ADMIN_INITIAL_PASSWORD", "Admin123!");
        String userPassword = resolveEnvOrDefault("USER_INITIAL_PASSWORD", "User123!");
        String insertSql = "INSERT IGNORE INTO utilisateur (username, password_hash, full_name, role, active) "
                + "VALUES (?, ?, ?, ?, 1)";
        try (PreparedStatement ps = DatabaseConnection.prepare(conn, insertSql)) {
            ps.setString(1, "admin");
            ps.setString(2, PasswordHasher.hash(adminPassword));
            ps.setString(3, "Administrateur Scolarité");
            ps.setString(4, Role.ADMIN.name());
            ps.executeUpdate();

            ps.setString(1, "user");
            ps.setString(2, PasswordHasher.hash(userPassword));
            ps.setString(3, "Utilisateur Standard");
            ps.setString(4, Role.USER.name());
            ps.executeUpdate();
        }
    }

    private static String resolveEnvOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return (value != null && !value.isBlank()) ? value : fallback;
    }
}
