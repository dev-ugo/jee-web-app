package com.s4m.jee.school.service;

/**
 * Unchecked business exception thrown when a domain or validation rule is violated
 * (duplicate key, capacity exceeded, book already borrowed, invalid grade, etc.).
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates a business exception with a user-facing error message.
     *
     * @param message the error message
     */
    public BusinessException(String message) {
        super(message);
    }
}
