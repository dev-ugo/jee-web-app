package com.s4m.jee.school.domain;

/**
 * Describes a referential cascade rule configured between two database tables and domain entities.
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
     * Creates a cascade rule descriptor.
     *
     * @param parentEntity the parent entity and column
     * @param childEntity the dependent child entity and column
     * @param foreignKeyName the SQL foreign key constraint name
     * @param onUpdateAction the SQL {@code ON UPDATE} action
     * @param onDeleteAction the SQL {@code ON DELETE} action
     * @param javaCascade the corresponding Java cascade mode
     * @param description a human-readable explanation of the propagation behavior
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
     * Returns the parent entity description.
     *
     * @return the parent entity description
     */
    public String getParentEntity() {
        return parentEntity;
    }

    /**
     * Returns the child entity description.
     *
     * @return the child entity description
     */
    public String getChildEntity() {
        return childEntity;
    }

    /**
     * Returns the SQL foreign key constraint name.
     *
     * @return the SQL foreign key constraint name
     */
    public String getForeignKeyName() {
        return foreignKeyName;
    }

    /**
     * Returns the SQL {@code ON UPDATE} rule.
     *
     * @return the SQL {@code ON UPDATE} rule
     */
    public String getOnUpdateAction() {
        return onUpdateAction;
    }

    /**
     * Returns the SQL {@code ON DELETE} rule.
     *
     * @return the SQL {@code ON DELETE} rule
     */
    public String getOnDeleteAction() {
        return onDeleteAction;
    }

    /**
     * Returns the Java cascade mode.
     *
     * @return the Java {@link CascadeType}
     */
    public CascadeType getJavaCascade() {
        return javaCascade;
    }

    /**
     * Returns the explanation of this cascade rule.
     *
     * @return the explanation of this cascade rule
     */
    public String getDescription() {
        return description;
    }
}
