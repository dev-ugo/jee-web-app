package com.s4m.jee.studentmanagement.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Gère les connexions JDBC vers MariaDB/MySQL à partir des variables d'environnement
 * {@code DB_URL}, {@code DB_USER} et {@code DB_PASSWORD}.
 * <p>
 * Maintient l'API statique historique pour {@link StudentDao} et expose {@link #openConnection()}
 * pour ouvrir des connexions dédiées compatibles avec les transactions et try-with-resources.
 * </p>
 */
public class DatabaseConnection {

    /**
     * Crée une instance ; les opérations passent par les méthodes statiques de la classe.
     */
    public DatabaseConnection() {
    }

    private static Connection connection = null;
    private static Statement statement = null;
    private static ResultSet resultSet = null;
    private static int errorCode;

    /**
     * Ouvre une nouvelle connexion JDBC dédiée configurée avec les délais de connexion et lecture.
     *
     * @return une connexion JDBC ouverte
     * @throws SQLException si la base de données est inaccessible ou mal configurée
     */
    public static Connection openConnection() throws SQLException {
        String url = resolveSetting("DB_URL");
        String user = resolveSetting("DB_USER");
        String password = resolveSetting("DB_PASSWORD");
        if (url == null || url.isBlank() || user == null || user.isBlank() || password == null || password.isEmpty()) {
            throw new SQLException("DB_URL, DB_USER et DB_PASSWORD requis.");
        }
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Pilote JDBC MySQL introuvable.", ex);
        }
        Properties settings = new Properties();
        settings.setProperty("user", user);
        settings.setProperty("password", password);
        settings.setProperty("connectTimeout", "5000");
        settings.setProperty("socketTimeout", "15000");
        return DriverManager.getConnection(url, settings);
    }

    /**
     * Prépare une requête paramétrée avec un délai d'exécution sécurisé de 10 secondes.
     *
     * @param conn la connexion JDBC ouverte
     * @param sql la requête SQL paramétrée
     * @return le {@link PreparedStatement} configuré
     * @throws SQLException si la préparation échoue
     */
    public static PreparedStatement prepare(Connection conn, String sql) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setQueryTimeout(10);
        return ps;
    }

    private static String resolveSetting(String name) {
        String value = System.getenv(name);
        if (value == null || value.isEmpty()) {
            value = System.getProperty(name);
        }
        return value;
    }

    /**
     * Charge le pilote JDBC et ouvre la connexion et l'instruction partagées.
     *
     * @return {@code null} en cas de succès, ou l'exception levée lors de la connexion
     */
    public static Exception connect() {
        try {
            statement = null;
            connection = openConnection();
            statement = connection.createStatement();
            return null;
        } catch (Exception e) {
            System.err.println("Connexion a la base impossible (configuration ou disponibilite).");
            return e;
        }
    }

    /**
     * Ferme l'instruction et la connexion partagées en journalisant toute erreur de nettoyage.
     *
     * @return le code d'état de fermeture (0 par défaut)
     */
    public static int close() {
        try {
            if (resultSet != null) {
                resultSet.close();
                resultSet = null;
            }
            if (statement != null) {
                statement.close();
                statement = null;
            }
            if (connection != null) {
                connection.close();
                connection = null;
            }
        } catch (Exception e) {
            System.err.println("Echec de fermeture de la connexion JDBC.");
        }
        return errorCode;
    }

    /**
     * Retourne la connexion JDBC partagée.
     *
     * @return la connexion JDBC partagée
     */
    public static Connection getConnection() {
        return connection;
    }

    /**
     * Définit la connexion JDBC partagée.
     *
     * @param connection la connexion JDBC partagée
     */
    public static void setConnection(Connection connection) {
        DatabaseConnection.connection = connection;
    }

    /**
     * Retourne l'instruction JDBC partagée.
     *
     * @return l'instruction JDBC partagée
     */
    public static Statement getStatement() {
        return statement;
    }

    /**
     * Définit l'instruction JDBC partagée et applique un délai d'exécution de 10 secondes.
     *
     * @param statement l'instruction JDBC partagée
     */
    public static void setStatement(Statement statement) {
        DatabaseConnection.statement = statement;
        if (statement != null) {
            try {
                statement.setQueryTimeout(10);
            } catch (SQLException e) {
                throw new IllegalStateException("Delai JDBC indisponible.");
            }
        }
    }

    /**
     * Retourne le jeu de résultats JDBC partagé.
     *
     * @return le jeu de résultats partagé
     */
    public static ResultSet getResultSet() {
        return resultSet;
    }

    /**
     * Définit le jeu de résultats JDBC partagé.
     *
     * @param resultSet le jeu de résultats partagé
     */
    public static void setResultSet(ResultSet resultSet) {
        DatabaseConnection.resultSet = resultSet;
    }
}
