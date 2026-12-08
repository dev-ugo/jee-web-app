package com.s4m.jee.studentmanagement.persistence;

/**
 * Exception d'accès aux données encapsulant les erreurs JDBC et contraintes d'intégrité.
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    /** Code d'erreur SQL renvoyé par le pilote JDBC / SGBD. */
    private final int sqlErrorCode;

    /**
     * Crée une exception d'accès aux données avec message et cause.
     *
     * @param message le message décrivant l'erreur
     * @param cause l'exception SQL d'origine
     * @param sqlErrorCode le code d'erreur SQL du SGBD (0 si inconnu)
     */
    public DataAccessException(String message, Throwable cause, int sqlErrorCode) {
        super(message, cause);
        this.sqlErrorCode = sqlErrorCode;
    }

    /**
     * Retourne le code d'erreur SQL renvoyé par le SGBD.
     *
     * @return le code d'erreur SQL
     */
    public int getSqlErrorCode() {
        return sqlErrorCode;
    }

    /**
     * Indique si l'erreur correspond à une violation de clé unique (code MySQL/MariaDB 1062).
     *
     * @return {@code true} en cas de doublon de clé
     */
    public boolean isDuplicateKey() {
        return sqlErrorCode == 1062;
    }
}
