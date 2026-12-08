package com.s4m.jee.studentmanagement.persistence;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.Inscrit;

/**
 * Interface d'accès aux données pour les inscriptions aux UV ({@link Inscrit}).
 */
public interface InscritRepository {

    /**
     * Recherche une inscription par sa clé composite {@code (code, studentNumber)}.
     *
     * @param uvCode le code de l'UV
     * @param studentNumber le numéro de l'élève
     * @return l'inscription si elle existe
     */
    Optional<Inscrit> findByKey(String uvCode, String studentNumber);

    /**
     * Recherche les inscriptions avec filtres facultatifs sur l'UV, l'élève et le statut.
     *
     * @param uvCode code UV facultatif
     * @param studentNumber numéro d'élève facultatif
     * @param statut statut pédagogique facultatif
     * @return la liste des inscriptions correspondantes
     */
    List<Inscrit> findFiltered(String uvCode, String studentNumber, String statut);

    /**
     * Retourne toutes les inscriptions d'un élève donné.
     *
     * @param studentNumber le numéro de l'élève
     * @return la liste des inscriptions de l'élève
     */
    List<Inscrit> findByStudent(String studentNumber);

    /**
     * Retourne toutes les inscriptions d'une UV donnée.
     *
     * @param uvCode le code de l'UV
     * @return la liste des inscrits de l'UV
     */
    List<Inscrit> findByUv(String uvCode);

    /**
     * Crée une nouvelle inscription.
     *
     * @param inscrit l'inscription à créer
     * @return {@code true} si l'insertion a réussi
     */
    boolean create(Inscrit inscrit);

    /**
     * Met à jour la note et le statut d'une inscription existante.
     *
     * @param uvCode le code de l'UV
     * @param studentNumber le numéro de l'élève
     * @param note la nouvelle note sur 20 ou {@code null}
     * @param statut le nouveau statut
     * @return {@code true} si la mise à jour a réussi
     */
    boolean updateGradeAndStatus(String uvCode, String studentNumber, BigDecimal note, String statut);

    /**
     * Supprime définitivement une inscription.
     *
     * @param uvCode le code de l'UV
     * @param studentNumber le numéro de l'élève
     * @return {@code true} si la suppression a réussi
     */
    boolean delete(String uvCode, String studentNumber);

    /**
     * Compte le nombre d'inscriptions associées à un élève.
     *
     * @param studentNumber le numéro de l'élève
     * @return le nombre d'inscriptions
     */
    int countByStudent(String studentNumber);
}
