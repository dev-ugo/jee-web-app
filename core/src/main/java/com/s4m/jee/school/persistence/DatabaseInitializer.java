package com.s4m.jee.school.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import com.s4m.jee.school.domain.Role;
import com.s4m.jee.school.security.PasswordHasher;

/**
 * Idempotently initializes the database schema and default user accounts ({@code admin} and {@code user})
 * on application startup.
 */
public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    /**
     * Creates any missing tables with InnoDB foreign-key cascades and seeds default accounts
     * when the {@code users} table is empty.
     */
    public static void ensureSchemaAndSeed() {
        try (Connection conn = DatabaseConnection.openConnection();
             Statement stmt = conn.createStatement()) {
            stmt.setQueryTimeout(15);

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS rooms ("
                    + "room_number INT NOT NULL PRIMARY KEY,"
                    + "primary_student_number VARCHAR(255) NULL,"
                    + "monthly_rent DECIMAL(10,2) NOT NULL DEFAULT 0.00,"
                    + "capacity INT NOT NULL DEFAULT 1,"
                    + "building VARCHAR(100) NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS students ("
                    + "student_number VARCHAR(255) NOT NULL PRIMARY KEY,"
                    + "room_number INT NULL,"
                    + "full_name VARCHAR(255) NOT NULL,"
                    + "age INT NOT NULL,"
                    + "address VARCHAR(1000),"
                    + "CONSTRAINT fk_students_room FOREIGN KEY (room_number) REFERENCES rooms(room_number) "
                    + "ON UPDATE CASCADE ON DELETE SET NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS books ("
                    + "call_number VARCHAR(100) NOT NULL PRIMARY KEY,"
                    + "borrower_number VARCHAR(255) NULL,"
                    + "title VARCHAR(255) NOT NULL,"
                    + "author VARCHAR(255) NULL,"
                    + "loan_date DATE NULL,"
                    + "CONSTRAINT fk_books_student FOREIGN KEY (borrower_number) REFERENCES students(student_number) "
                    + "ON UPDATE CASCADE ON DELETE SET NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS book_loans ("
                    + "id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,"
                    + "book_call_number VARCHAR(100) NOT NULL,"
                    + "student_number VARCHAR(255) NULL,"
                    + "student_name_snapshot VARCHAR(255) NULL,"
                    + "borrowed_at DATE NOT NULL,"
                    + "returned_at DATE NULL,"
                    + "CONSTRAINT fk_book_loans_book FOREIGN KEY (book_call_number) REFERENCES books(call_number) "
                    + "ON UPDATE CASCADE ON DELETE CASCADE,"
                    + "CONSTRAINT fk_book_loans_student FOREIGN KEY (student_number) REFERENCES students(student_number) "
                    + "ON UPDATE CASCADE ON DELETE SET NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS courses ("
                    + "code VARCHAR(50) NOT NULL PRIMARY KEY,"
                    + "title VARCHAR(255) NOT NULL,"
                    + "hours INT NOT NULL DEFAULT 30,"
                    + "credits INT NOT NULL DEFAULT 3,"
                    + "capacity INT NOT NULL DEFAULT 30,"
                    + "coordinator VARCHAR(255) NOT NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS enrollments ("
                    + "course_code VARCHAR(50) NOT NULL,"
                    + "student_number VARCHAR(255) NOT NULL,"
                    + "grade DECIMAL(4,2) NULL,"
                    + "status VARCHAR(30) NOT NULL DEFAULT 'ENROLLED',"
                    + "enrolled_at DATE NOT NULL,"
                    + "PRIMARY KEY (course_code, student_number),"
                    + "CONSTRAINT fk_enrollments_course FOREIGN KEY (course_code) REFERENCES courses(code) "
                    + "ON UPDATE CASCADE ON DELETE CASCADE,"
                    + "CONSTRAINT fk_enrollments_student FOREIGN KEY (student_number) REFERENCES students(student_number) "
                    + "ON UPDATE CASCADE ON DELETE CASCADE"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");

            stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users ("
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
            System.err.println("Automatic database initialization skipped: " + ex.getMessage());
        }
    }

    private static void seedDefaultUsers(Connection conn) throws SQLException {
        String countSql = "SELECT COUNT(*) FROM users";
        try (PreparedStatement ps = DatabaseConnection.prepare(conn, countSql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next() && rs.getInt(1) > 0) {
                return;
            }
        }
        String adminPassword = resolveEnvOrDefault("ADMIN_INITIAL_PASSWORD", "Admin123!");
        String userPassword = resolveEnvOrDefault("USER_INITIAL_PASSWORD", "User123!");
        String insertSql = "INSERT IGNORE INTO users (username, password_hash, full_name, role, active) "
                + "VALUES (?, ?, ?, ?, 1)";
        try (PreparedStatement ps = DatabaseConnection.prepare(conn, insertSql)) {
            ps.setString(1, "admin");
            ps.setString(2, PasswordHasher.hash(adminPassword));
            ps.setString(3, "School Administrator");
            ps.setString(4, Role.ADMIN.name());
            ps.executeUpdate();

            ps.setString(1, "user");
            ps.setString(2, PasswordHasher.hash(userPassword));
            ps.setString(3, "Standard User");
            ps.setString(4, Role.USER.name());
            ps.executeUpdate();
        }
    }

    private static String resolveEnvOrDefault(String key, String fallback) {
        String value = System.getenv(key);
        return (value != null && !value.isBlank()) ? value : fallback;
    }
}
