package com.s4m.jee.school.service;

import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Role;
import com.s4m.jee.school.domain.User;

/**
 * Business service contract for authentication, registration, and user account management.
 */
public interface AuthService {

    /**
     * Authenticates a user by username and plain-text password.
     *
     * @param username the login username
     * @param rawPassword the plain-text password
     * @return the authenticated user without password hash, or empty if credentials are invalid
     */
    Optional<User> authenticate(String username, String rawPassword);

    /**
     * Registers a new standard user account.
     *
     * @param username the desired username
     * @param rawPassword the plain-text password
     * @param fullName the user's full name
     */
    void registerStandardUser(String username, String rawPassword, String fullName);

    /**
     * Creates a new user account with the specified role.
     *
     * @param username the login username
     * @param rawPassword the plain-text password
     * @param fullName the user's full name
     * @param role the assigned role
     */
    void createUser(String username, String rawPassword, String fullName, Role role);

    /**
     * Returns all user accounts with password hashes stripped.
     *
     * @return all users
     */
    List<User> findAllUsers();

    /**
     * Updates a user's role while protecting the last active administrator.
     *
     * @param userId the target user identifier
     * @param newRole the new role
     */
    void updateUserRole(int userId, Role newRole);

    /**
     * Enables or disables a user account while preventing self-lockout and protecting the last admin.
     *
     * @param userId the target user identifier
     * @param active {@code true} to enable, {@code false} to disable
     * @param actingUserId the identifier of the currently logged-in admin
     */
    void setUserActive(int userId, boolean active, int actingUserId);

    /**
     * Deletes a user account while preventing self-deletion and protecting the last active admin.
     *
     * @param userId the target user identifier
     * @param actingUserId the identifier of the currently logged-in admin
     */
    void deleteUser(int userId, int actingUserId);
}
