package com.s4m.jee.school.persistence;

import java.util.List;
import java.util.Optional;

/**
 * Generic data access contract for basic CRUD operations.
 *
 * @param <T> the domain entity type
 * @param <ID> the primary key type
 */
public interface GenericDao<T, ID> {

    /**
     * Finds an entity by its primary key.
     *
     * @param id the primary key
     * @return an {@link Optional} containing the entity if found
     */
    Optional<T> findById(ID id);

    /**
     * Returns all stored entities.
     *
     * @return the ordered list of entities
     */
    List<T> findAll();

    /**
     * Inserts a new entity into the database.
     *
     * @param entity the entity to create
     * @return {@code true} if the insert succeeded
     */
    boolean create(T entity);

    /**
     * Deletes an entity by its primary key.
     *
     * @param id the primary key to delete
     * @return {@code true} if a row was deleted
     */
    boolean deleteById(ID id);
}
