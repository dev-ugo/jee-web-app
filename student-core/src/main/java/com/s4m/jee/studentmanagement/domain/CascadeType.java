package com.s4m.jee.studentmanagement.domain;

/**
 * Définit les modes de propagation en cascade appliqués entre les entités du modèle relationnel.
 * <p>
 * Aligne la sémantique de la couche métier Java avec les contraintes SQL InnoDB
 * ({@code ON UPDATE CASCADE}, {@code ON DELETE CASCADE}, {@code ON DELETE SET NULL}).
 * </p>
 */
public enum CascadeType {
    /** Propagation à la création des entités associées. */
    PERSIST,
    /** Propagation des mises à jour (notamment renommage de clé primaire) vers les entités liées. */
    MERGE,
    /** Suppression en cascade des enregistrements dépendants afin d'éviter toute donnée orpheline. */
    REMOVE,
    /** Dissociation sécurisée (mise à {@code NULL}) lorsque l'entité liée doit rester conservée. */
    SET_NULL,
    /** Suppression automatique des enfants devenus orphelins. */
    ORPHAN_REMOVAL,
    /** Combinaison de toutes les opérations de propagation. */
    ALL
}
