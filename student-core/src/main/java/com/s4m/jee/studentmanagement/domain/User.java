package com.s4m.jee.studentmanagement.domain;

import java.time.LocalDateTime;

/**
 * Représente un compte utilisateur authentifié dans l'application (administrateur ou utilisateur standard).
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
     * Crée un utilisateur vide actif avec le rôle {@link Role#USER}.
     */
    public User() {
        this.role = Role.USER;
        this.active = true;
    }

    /**
     * Crée un utilisateur complet.
     *
     * @param id l'identifiant unique de l'utilisateur
     * @param username le nom de connexion unique
     * @param passwordHash l'empreinte sécurisée PBKDF2 du mot de passe
     * @param fullName le nom complet affiché
     * @param role le rôle applicatif ({@link Role#ADMIN} ou {@link Role#USER})
     * @param active indique si le compte est actif
     * @param createdAt la date de création du compte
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
     * Retourne l'identifiant unique de l'utilisateur.
     *
     * @return l'identifiant
     */
    public int getId() {
        return id;
    }

    /**
     * Définit l'identifiant unique de l'utilisateur.
     *
     * @param id l'identifiant
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Retourne le nom de connexion unique.
     *
     * @return le nom de connexion
     */
    public String getUsername() {
        return username;
    }

    /**
     * Définit le nom de connexion unique.
     *
     * @param username le nom de connexion
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Retourne le hash salé du mot de passe.
     *
     * @return l'empreinte PBKDF2 du mot de passe
     */
    public String getPasswordHash() {
        return passwordHash;
    }

    /**
     * Définit le hash salé du mot de passe.
     *
     * @param passwordHash l'empreinte PBKDF2 du mot de passe
     */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Retourne le nom complet affiché dans l'interface.
     *
     * @return le nom complet
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Définit le nom complet affiché dans l'interface.
     *
     * @param fullName le nom complet
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /**
     * Retourne le rôle applicatif de l'utilisateur.
     *
     * @return le rôle
     */
    public Role getRole() {
        return role;
    }

    /**
     * Définit le rôle applicatif de l'utilisateur.
     *
     * @param role le rôle
     */
    public void setRole(Role role) {
        this.role = role != null ? role : Role.USER;
    }

    /**
     * Indique si le compte est autorisé à se connecter.
     *
     * @return {@code true} si le compte est actif
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Définit l'état d'activation du compte.
     *
     * @param active {@code true} pour activer le compte
     */
    public void setActive(boolean active) {
        this.active = active;
    }

    /**
     * Retourne la date de création du compte.
     *
     * @return la date de création
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Définit la date de création du compte.
     *
     * @param createdAt la date de création
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Indique si cet utilisateur possède le rôle administrateur.
     *
     * @return {@code true} si le rôle est {@link Role#ADMIN}
     */
    public boolean isAdmin() {
        return Role.ADMIN.equals(this.role);
    }

    /**
     * Retourne une copie sécurisée sans le hash du mot de passe pour le stockage en session HTTP.
     *
     * @return une instance {@link User} dépourvue d'empreinte de mot de passe
     */
    public User withoutPasswordHash() {
        return new User(id, username, null, fullName, role, active, createdAt);
    }
}
