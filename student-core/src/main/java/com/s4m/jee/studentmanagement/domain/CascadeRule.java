package com.s4m.jee.studentmanagement.domain;

/**
 * Décrit une règle de cascade référentielle configurée entre deux tables et entités du projet.
 */
public class CascadeRule {

    private final String parentEntity;
    private final String childEntity;
    private final String foreignKeyName;
    private final String onUpdateAction;
    private final String onDeleteAction;
    private final CascadeType javaCascade;
    private final String description;

    /**
     * Crée une description de règle de cascade.
     *
     * @param parentEntity l'entité parente (ex. {@code Student / eleve})
     * @param childEntity l'entité enfant liée (ex. {@code Inscrit / inscrit})
     * @param foreignKeyName le nom de la contrainte SQL
     * @param onUpdateAction l'action SQL lors d'une mise à jour de clé
     * @param onDeleteAction l'action SQL lors d'une suppression du parent
     * @param javaCascade le mode de cascade côté modèle/service Java
     * @param description l'explication métier de la propagation
     */
    public CascadeRule(String parentEntity, String childEntity, String foreignKeyName,
            String onUpdateAction, String onDeleteAction, CascadeType javaCascade, String description) {
        this.parentEntity = parentEntity;
        this.childEntity = childEntity;
        this.foreignKeyName = foreignKeyName;
        this.onUpdateAction = onUpdateAction;
        this.onDeleteAction = onDeleteAction;
        this.javaCascade = javaCascade;
        this.description = description;
    }

    /**
     * Retourne le nom de l'entité parente.
     *
     * @return l'entité parente
     */
    public String getParentEntity() {
        return parentEntity;
    }

    /**
     * Retourne le nom de l'entité enfant.
     *
     * @return l'entité enfant
     */
    public String getChildEntity() {
        return childEntity;
    }

    /**
     * Retourne le nom de la clé étrangère SQL.
     *
     * @return le nom de contrainte
     */
    public String getForeignKeyName() {
        return foreignKeyName;
    }

    /**
     * Retourne l'action configurée pour {@code ON UPDATE}.
     *
     * @return l'action {@code ON UPDATE}
     */
    public String getOnUpdateAction() {
        return onUpdateAction;
    }

    /**
     * Retourne l'action configurée pour {@code ON DELETE}.
     *
     * @return l'action {@code ON DELETE}
     */
    public String getOnDeleteAction() {
        return onDeleteAction;
    }

    /**
     * Retourne le type de cascade côté couche métier Java.
     *
     * @return le {@link CascadeType}
     */
    public CascadeType getJavaCascade() {
        return javaCascade;
    }

    /**
     * Retourne la description métier de la règle.
     *
     * @return la description
     */
    public String getDescription() {
        return description;
    }
}
