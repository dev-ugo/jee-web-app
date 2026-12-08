package com.s4m.jee.studentmanagement.persistence;

import com.s4m.jee.studentmanagement.domain.UV;

/**
 * Interface d'accès aux données pour l'entité {@link UV}.
 */
public interface UvRepository extends GenericDao<UV, String> {

    /**
     * Met à jour une UV, y compris un changement de code propagé en cascade vers {@code inscrit.code}.
     *
     * @param originalCode le code actuel de l'UV
     * @param updated les nouvelles valeurs de l'UV
     * @return {@code true} si la mise à jour a réussi
     */
    boolean update(String originalCode, UV updated);

    /**
     * Compte le nombre d'inscriptions actives (non annulées) pour une UV donnée.
     *
     * @param code le code de l'UV
     * @return le nombre d'inscrits
     */
    int countActiveEnrollments(String code);

    /**
     * Compte toutes les inscriptions (tous statuts) pour une UV donnée.
     *
     * @param code le code de l'UV
     * @return le nombre total d'inscriptions
     */
    int countAllEnrollments(String code);
}
