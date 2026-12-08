package com.s4m.jee.school.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens dedicated JDBC connections to MariaDB/MySQL using the {@code DB_URL}, {@code DB_USER},
 * and {@code DB_PASSWORD} environment variables or system properties.
 */
public final class DatabaseConnection {

    private static final int DEFAULT_QUERY_TIMEOUT_SECONDS = 10;

    private DatabaseConnection() {
    }

    /**
     * Opens a new JDBC connection with connect and socket timeouts configured.
     *
     * @return an open JDBC connection
     * @throws SQLException if configuration is missing or the database is unreachable
     */
    public static Connection openConnection() throws SQLException {
        String url = resolveSetting("DB_URL");
        String user = resolveSetting("DB_USER");
        String password = resolveSetting("DB_PASSWORD");
        if (url == null || url.isBlank() || user == null || user.isBlank() || password == null || password.isEmpty()) {
            throw new SQLException("DB_URL, DB_USER, and DB_PASSWORD are required.");
        }
        try {
            Class.forName("com.mysql.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC driver not found.", ex);
        }
        Properties settings = new Properties();
        settings.setProperty("user", user);
        settings.setProperty("password", password);
        settings.setProperty("connectTimeout", "5000");
        settings.setProperty("socketTimeout", "15000");
        return DriverManager.getConnection(url, settings);
    }

    /**
     * Prepares a parameterized SQL statement with a standard execution timeout.
     *
     * @param conn an open JDBC connection
     * @param sql the parameterized SQL query
     * @return the configured {@link PreparedStatement}
     * @throws SQLException if statement preparation fails
     */
    public static PreparedStatement prepare(Connection conn, String sql) throws SQLException {
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setQueryTimeout(DEFAULT_QUERY_TIMEOUT_SECONDS);
        return ps;
    }

    private static String resolveSetting(String name) {
        String value = System.getenv(name);
        if (value == null || value.isEmpty()) {
            value = System.getProperty(name);
        }
        return value;
    }
}
