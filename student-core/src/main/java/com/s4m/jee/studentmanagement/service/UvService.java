package com.s4m.jee.studentmanagement.service;

import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.Inscrit;
import com.s4m.jee.studentmanagement.domain.UV;

/**
 * Contrat métier de gestion des Unités de Valeur ({@link UV}).
 */
public interface UvService {

    /**
     * Retourne toutes les UV avec le nombre d'inscrits actifs.
     *
     * @return la liste des UV
     */
    List<UV> findAll();

    /**
     * Recherche une UV par son code unique.
     *
     * @param code le code de l'UV
     * @return l'UV si elle existe
     */
    Optional<UV> findByCode(String code);

    /**
     * Retourne les inscriptions associées à une UV.
     *
     * @param code le code de l'UV
     * @return la liste des inscrits de l'UV
     */
    List<Inscrit> findEnrollments(String code);

    /**
     * Crée une nouvelle UV après validation des données métier.
     *
     * @param uv l'UV à créer
     */
    void createUv(UV uv);

    /**
     * Modifie une UV, y compris son code (propagation en cascade vers {@code inscrit.code}).
     *
     * @param originalCode le code actuel de l'UV
     * @param updated les nouvelles valeurs de l'UV
     * @return le rapport de cascade
     */
    CascadeReport updateUv(String originalCode, UV updated);

    /**
     * Supprime une UV et toutes ses inscriptions en cascade.
     *
     * @param code le code de l'UV à supprimer
     * @return le rapport de cascade
     */
    CascadeReport deleteUv(String code);
}
