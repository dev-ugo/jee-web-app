package com.s4m.jee.studentmanagement.persistence;

import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.Role;
import com.s4m.jee.studentmanagement.domain.User;

/**
 * Interface d'accès aux données pour les comptes utilisateurs ({@link User}).
 */
public interface UserRepository extends GenericDao<User, Integer> {

    /**
     * Recherche un utilisateur par son identifiant de connexion.
     *
     * @param username le nom de connexion unique
     * @return l'utilisateur si trouvé
     */
    Optional<User> findByUsername(String username);

    /**
     * Met à jour le rôle d'un utilisateur.
     *
     * @param userId l'identifiant de l'utilisateur
     * @param role le nouveau rôle
     * @return {@code true} si la mise à jour a réussi
     */
    boolean updateRole(int userId, Role role);

    /**
     * Active ou désactive un compte utilisateur.
     *
     * @param userId l'identifiant de l'utilisateur
     * @param active le nouvel état d'activation
     * @return {@code true} si la mise à jour a réussi
     */
    boolean updateActive(int userId, boolean active);

    /**
     * Compte le nombre d'administrateurs actuellement actifs.
     *
     * @return le nombre d'administrateurs actifs
     */
    int countActiveAdmins();
}
