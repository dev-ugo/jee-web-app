package com.s4m.jee.studentmanagement.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.EmpruntHistorique;
import com.s4m.jee.studentmanagement.domain.Livre;

/**
 * Contrat métier de gestion des livres : CRUD, emprunt exclusif, retour, historique
 * et cascade sur renommage ou suppression.
 */
public interface LivreService {

    /**
     * Recherche les livres par mot-clé et disponibilité.
     *
     * @param keyword recherche sur la cote, le titre, l'auteur ou l'emprunteur
     * @param availability {@code available}, {@code borrowed} ou {@code null}
     * @return la liste correspondante
     */
    List<Livre> search(String keyword, String availability);

    /**
     * Retourne l'ensemble des livres de la bibliothèque.
     *
     * @return la liste des livres
     */
    List<Livre> findAll();

    /**
     * Recherche un livre par sa cote unique.
     *
     * @param cote la cote du livre
     * @return le livre s'il existe
     */
    Optional<Livre> findByCote(String cote);

    /**
     * Retourne l'historique des emprunts d'un livre donné.
     *
     * @param cote la cote du livre
     * @return l'historique trié du plus récent au plus ancien
     */
    List<EmpruntHistorique> findHistory(String cote);

    /**
     * Retourne les derniers mouvements d'emprunt de la bibliothèque.
     *
     * @param limit le nombre maximal d'entrées
     * @return la liste des mouvements récents
     */
    List<EmpruntHistorique> findRecentHistory(int limit);

    /**
     * Crée un nouveau livre dans le catalogue.
     *
     * @param livre le livre à enregistrer
     */
    void createLivre(Livre livre);

    /**
     * Met à jour un livre, y compris sa cote (propagation en cascade vers l'historique des prêts).
     *
     * @param originalCote la cote actuelle
     * @param updated les nouvelles données du livre
     * @return le rapport de cascade
     */
    CascadeReport updateLivre(String originalCote, Livre updated);

    /**
     * Supprime un livre et son historique d'emprunts en cascade.
     *
     * @param cote la cote du livre à supprimer
     * @return le rapport de cascade
     */
    CascadeReport deleteLivre(String cote);

    /**
     * Attribue un livre disponible à un élève (interdit tout double emprunt simultané).
     *
     * @param cote la cote du livre
     * @param studentNumber le numéro de l'élève emprunteur
     * @param loanDate la date de prêt (date du jour si {@code null})
     */
    void borrowLivre(String cote, String studentNumber, LocalDate loanDate);

    /**
     * Enregistre le retour d'un livre emprunté et clôture son historique.
     *
     * @param cote la cote du livre restitué
     */
    void returnLivre(String cote);
}
