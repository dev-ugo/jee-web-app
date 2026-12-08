package com.s4m.jee.school.domain;

/**
 * Defines cascade propagation modes applied between related entities, aligned with
 * InnoDB foreign key constraints ({@code ON UPDATE CASCADE}, {@code ON DELETE CASCADE},
 * {@code ON DELETE SET NULL}).
 */
public enum CascadeType {
    /** Propagate creation to associated entities. */
    PERSIST,
    /** Propagate updates (including primary key renames) to related entities. */
    MERGE,
    /** Cascade deletion of dependent records to prevent orphans. */
    REMOVE,
    /** Safely detach related records by setting their foreign key to {@code NULL}. */
    SET_NULL,
    /** Automatically delete child records that lose their parent. */
    ORPHAN_REMOVAL,
    /** Apply all cascade propagation operations. */
    ALL
}
