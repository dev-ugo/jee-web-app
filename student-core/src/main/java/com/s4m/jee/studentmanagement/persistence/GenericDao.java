package com.s4m.jee.studentmanagement.persistence;

import java.util.List;
import java.util.Optional;

/**
 * Contrat générique d'accès aux données (DAO) pour les opérations CRUD de base.
 *
 * @param <T> le type de l'entité métier
 * @param <ID> le type de la clé primaire
 */
public interface GenericDao<T, ID> {

    /**
     * Recherche une entité par sa clé primaire.
     *
     * @param id la clé primaire recherchée
     * @return un {@link Optional} contenant l'entité si trouvée
     */
    Optional<T> findById(ID id);

    /**
     * Retourne l'ensemble des entités enregistrées.
     *
     * @return la liste ordonnée des entités
     */
    List<T> findAll();

    /**
     * Insère une nouvelle entité en base de données.
     *
     * @param entity l'entité à créer
     * @return {@code true} si l'insertion a réussi
     */
    boolean create(T entity);

    /**
     * Supprime une entité à partir de sa clé primaire.
     *
     * @param id la clé primaire à supprimer
     * @return {@code true} si un enregistrement a été supprimé
     */
    boolean deleteById(ID id);
}
