package com.s4m.jee.studentmanagement.domain;

/**
 * Définit les rôles applicatifs permettant de séparer les droits administrateur et utilisateur standard.
 */
public enum Role {

    /** Administrateur disposant d'un accès complet CRUD, gestion des utilisateurs et audit cascade. */
    ADMIN("Administrateur"),

    /** Utilisateur standard autorisé à consulter les fiches et emprunter/retourner des livres. */
    USER("Utilisateur");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    /**
     * Retourne le libellé lisible du rôle en français.
     *
     * @return le libellé du rôle
     */
    public String getLabel() {
        return label;
    }

    /**
     * Convertit une chaîne en {@link Role}, avec {@link #USER} par défaut.
     *
     * @param value la valeur textuelle du rôle
     * @return le rôle correspondant
     */
    public static Role fromString(String value) {
        if (value == null) {
            return USER;
        }
        if ("ADMIN".equalsIgnoreCase(value.trim())) {
            return ADMIN;
        }
        return USER;
    }
}
