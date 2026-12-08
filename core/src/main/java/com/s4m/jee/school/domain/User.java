package com.s4m.jee.school.domain;

import java.time.LocalDateTime;

/**
 * Represents an authenticated user account in the application.
 */
public class User {

    private int id;
    private String username;
    private String passwordHash;
    private String fullName;
    private Role role;
    private boolean active;
    private LocalDateTime createdAt;

    /**
     * Creates an active standard user account.
     */
    public User() {
        this.role = Role.USER;
        this.active = true;
    }

    /**
     * Creates a user account with all attributes.
     *
     * @param id the user identifier
     * @param username the unique login username
     * @param passwordHash the PBKDF2 password hash
     * @param fullName the display full name
     * @param role the application role
     * @param active whether the account is enabled
     * @param createdAt the account creation timestamp
     */
    public User(int id, String username, String passwordHash, String fullName, Role role,
            boolean active, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.role = role != null ? role : Role.USER;
        this.active = active;
        this.createdAt = createdAt;
    }

    /**
     * Returns the user identifier.
     *
     * @return the user identifier
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the user identifier.
     *
     * @param id the user identifier
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the unique username.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the unique username.
     *
     * @param username the username
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Returns the salted password hash.
     *
     * @return the password hash
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Sets the salted password hash.
     *
     * @param passwordHash the password hash
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Returns the user's full display name.
     *
     * @return the full name
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Sets the user's full display name.
     *
     * @param fullName the full name
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Returns the user's role.
     *
     * @return the role
     */
    public Role getRole() {
        return role;
    }

    /**
     * Sets the user's role.
     *
     * @param role the role
     */
    public void setRole(Role role) {
        this.role = role != null ? role : Role.USER;
    }

    /**
     * Returns whether the account is active.
     *
     * @return {@code true} if active
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Sets whether the account is active.
     *
     * @param active {@code true} to enable the account
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Returns the account creation timestamp.
     *
     * @return the creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the account creation timestamp.
     *
     * @param createdAt the creation timestamp
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns whether this user has the administrator role.
     *
     * @return {@code true} if the role is {@link Role#ADMIN}
     */
    public boolean isAdmin() {
        return Role.ADMIN.equals(this.role);
    }

    /**
     * Returns a copy of this user with the password hash cleared for safe HTTP session storage.
     *
     * @return a sanitized {@link User} instance without password hash
     */
    public User withoutPasswordHash() {
        return new User(id, username, null, fullName, role, active, createdAt);
    }
}
