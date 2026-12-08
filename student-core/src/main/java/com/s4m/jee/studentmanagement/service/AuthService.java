package com.s4m.jee.studentmanagement.service;

import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.Role;
import com.s4m.jee.studentmanagement.domain.User;

/**
 * Contrat métier d'authentification et de gestion des comptes utilisateurs et des rôles.
 */
public interface AuthService {

    /**
     * Authentifie un utilisateur à partir de son identifiant et de son mot de passe.
     *
     * @param username l'identifiant saisi
     * @param rawPassword le mot de passe en clair
     * @return l'utilisateur authentifié (sans son hash de mot de passe) si les identifiants sont valides
     */
    Optional<User> authenticate(String username, String rawPassword);

    /**
     * Crée un compte standard ({@link Role#USER}) via l'écran d'inscription publique.
     *
     * @param username l'identifiant souhaité
     * @param rawPassword le mot de passe en clair
     * @param fullName le nom complet affiché
     */
    void registerStandardUser(String username, String rawPassword, String fullName);

    /**
     * Crée un utilisateur depuis l'interface administrateur avec choix explicite du rôle.
     *
     * @param username l'identifiant unique
     * @param rawPassword le mot de passe en clair
     * @param fullName le nom complet
     * @param role le rôle attribué ({@link Role#ADMIN} ou {@link Role#USER})
     */
    void createUser(String username, String rawPassword, String fullName, Role role);

    /**
     * Retourne tous les comptes utilisateurs (sans leurs empreintes de mot de passe).
     *
     * @return la liste des utilisateurs
     */
    List<User> findAllUsers();

    /**
     * Modifie le rôle d'un utilisateur tout en protégeant le dernier administrateur actif.
     *
     * @param userId l'identifiant de l'utilisateur cible
     * @param newRole le nouveau rôle
     */
    void updateUserRole(int userId, Role newRole);

    /**
     * Active ou désactive un compte utilisateur en empêchant la désactivation du dernier administrateur.
     *
     * @param userId l'identifiant de l'utilisateur
     * @param active le nouvel état
     * @param actingUserId l'identifiant de l'administrateur effectuant l'action
     */
    void setUserActive(int userId, boolean active, int actingUserId);

    /**
     * Supprime un compte utilisateur en empêchant l'auto-suppression et la suppression du dernier admin.
     *
     * @param userId l'identifiant du compte à supprimer
     * @param actingUserId l'identifiant de l'administrateur connecté
     */
    void deleteUser(int userId, int actingUserId);
}
