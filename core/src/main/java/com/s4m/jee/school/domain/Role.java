package com.s4m.jee.school.domain;

/**
 * Defines application roles used to separate administrator and standard user permissions.
 */
public enum Role {

    /** Administrator with full CRUD, user management, CSV export, and cascade audit permissions. */
    ADMIN("Administrator"),

    /** Standard user with read access, book borrow/return, and display preferences. */
    USER("User");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    /**
     * Returns the human-readable role label.
     *
     * @return the role label
     */
    public String getLabel() {
        return label;
    }

    /**
     * Parses a role string, defaulting to {@link #USER} for unknown values.
     *
     * @param value the role string
     * @return the resolved {@link Role}
     */
    public static Role fromString(String value) {
        if (value != null && "ADMIN".equalsIgnoreCase(value.trim())) {
            return ADMIN;
        }
        return USER;
    }
}
