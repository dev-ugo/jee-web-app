package com.s4m.jee.school.persistence;

import java.util.Optional;
import com.s4m.jee.school.domain.Role;
import com.s4m.jee.school.domain.User;

/**
 * Data access contract for {@link User} accounts.
 */
public interface UserRepository extends GenericDao<User, Integer> {

    /**
     * Finds a user account by its unique username.
     *
     * @param username the username
     * @return the matching user, if present
     */
    Optional<User> findByUsername(String username);

    /**
     * Updates a user's role.
     *
     * @param userId the user identifier
     * @param role the new role
     * @return {@code true} if updated
     */
    boolean updateRole(int userId, Role role);

    /**
     * Enables or disables a user account.
     *
     * @param userId the user identifier
     * @param active {@code true} to enable, {@code false} to disable
     * @return {@code true} if updated
     */
    boolean updateActive(int userId, boolean active);

    /**
     * Counts currently active administrator accounts.
     *
     * @return active admin count
     */
    int countActiveAdmins();
}
