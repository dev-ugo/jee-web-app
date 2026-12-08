package com.s4m.jee.school.persistence;

/**
 * Unchecked exception wrapping JDBC and database constraint errors.
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    /** Vendor SQL error code returned by the JDBC driver or database. */
    private final int sqlErrorCode;

    /**
     * Creates a data access exception.
     *
     * @param message human-readable description of the failure
     * @param cause underlying SQL exception
     * @param sqlErrorCode vendor SQL error code (0 if unknown)
     */
    public DataAccessException(String message, Throwable cause, int sqlErrorCode) {
        super(message, cause);
        this.sqlErrorCode = sqlErrorCode;
    }

    /**
     * Returns the vendor SQL error code.
     *
     * @return the SQL error code
     */
    public int getSqlErrorCode() {
        return sqlErrorCode;
    }

    /**
     * Returns whether the error represents a unique key constraint violation (MySQL/MariaDB 1062).
     *
     * @return {@code true} on duplicate key violation
     */
    public boolean isDuplicateKey() {
        return sqlErrorCode == 1062;
    }
}
