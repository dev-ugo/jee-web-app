package com.s4m.jee.studentmanagement.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.Inscrit;

/**
 * Contrat métier de gestion des inscriptions des élèves aux UV ({@link Inscrit}).
 */
public interface InscritService {

    /**
     * Recherche les inscriptions avec filtres facultatifs sur l'UV, l'élève et le statut.
     *
     * @param uvCode le code de l'UV (facultatif)
     * @param studentNumber le numéro de l'élève (facultatif)
     * @param statut le statut pédagogique (facultatif)
     * @return la liste filtrée des inscriptions
     */
    List<Inscrit> findFiltered(String uvCode, String studentNumber, String statut);

    /**
     * Recherche une inscription précise par sa clé composite.
     *
     * @param uvCode le code de l'UV
     * @param studentNumber le numéro de l'élève
     * @return l'inscription si trouvée
     */
    Optional<Inscrit> findByKey(String uvCode, String studentNumber);

    /**
     * Inscrit un élève à une UV en contrôlant l'existence des entités, les doublons,
     * la capacité de l'UV et la validité éventuelle de la note.
     *
     * @param uvCode le code de l'UV
     * @param studentNumber le numéro de l'élève
     * @param note la note initiale sur 20 (facultative)
     * @param statut le statut initial (déduit automatiquement si vide)
     */
    void enrollStudent(String uvCode, String studentNumber, BigDecimal note, String statut);

    /**
     * Modifie la note et/ou le statut d'une inscription existante.
     *
     * @param uvCode le code de l'UV
     * @param studentNumber le numéro de l'élève
     * @param note la nouvelle note sur 20 (peut être {@code null})
     * @param statut le nouveau statut
     */
    void updateEnrollment(String uvCode, String studentNumber, BigDecimal note, String statut);

    /**
     * Annule et supprime définitivement une inscription.
     *
     * @param uvCode le code de l'UV
     * @param studentNumber le numéro de l'élève
     */
    void deleteEnrollment(String uvCode, String studentNumber);
}
