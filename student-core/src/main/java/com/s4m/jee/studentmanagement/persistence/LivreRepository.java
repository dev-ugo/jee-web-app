package com.s4m.jee.studentmanagement.persistence;

import java.time.LocalDate;
import java.util.List;
import com.s4m.jee.studentmanagement.domain.EmpruntHistorique;
import com.s4m.jee.studentmanagement.domain.Livre;

/**
 * Interface d'accès aux données pour les livres ({@link Livre}) et l'historique des emprunts
 * ({@link EmpruntHistorique}).
 */
public interface LivreRepository extends GenericDao<Livre, String> {

    /**
     * Met à jour les informations d'un livre, y compris un changement de cote propagé en cascade
     * vers l'historique des emprunts.
     *
     * @param originalCote la cote actuelle
     * @param updated les nouvelles valeurs du livre
     * @return {@code true} si le livre a été modifié
     */
    boolean update(String originalCote, Livre updated);

    /**
     * Recherche les livres par filtre de disponibilité et mot-clé.
     *
     * @param keyword recherche sur la cote, le titre ou l'auteur
     * @param availability {@code available}, {@code borrowed} ou {@code null} pour tous
     * @return la liste correspondante
     */
    List<Livre> search(String keyword, String availability);

    /**
     * Retourne tous les livres actuellement empruntés par un élève donné.
     *
     * @param studentNumber le numéro de l'élève
     * @return la liste des livres empruntés
     */
    List<Livre> findByBorrower(String studentNumber);

    /**
     * Enregistre atomiquement l'emprunt d'un livre disponible par un élève et crée l'entrée d'historique.
     *
     * @param cote la cote du livre
     * @param studentNumber le numéro de l'élève emprunteur
     * @param studentNameSnapshot le nom de l'élève au moment de l'emprunt
     * @param datePret la date de prêt
     * @return {@code true} si l'emprunt a été enregistré (échoue si le livre n'est plus disponible)
     */
    boolean borrowBook(String cote, String studentNumber, String studentNameSnapshot, LocalDate datePret);

    /**
     * Enregistre atomiquement le retour d'un livre emprunté et clôture l'entrée d'historique en cours.
     *
     * @param cote la cote du livre retourné
     * @param returnDate la date de retour
     * @return {@code true} si le livre était emprunté et a été restitué
     */
    boolean returnBook(String cote, LocalDate returnDate);

    /**
     * Clôture les emprunts actifs d'un élève avant sa suppression en cascade.
     *
     * @param studentNumber le numéro de l'élève
     * @param returnDate la date de clôture
     * @return le nombre de livres restitués automatiquement
     */
    int releaseAllByStudent(String studentNumber, LocalDate returnDate);

    /**
     * Retourne l'historique des emprunts pour un livre donné.
     *
     * @param cote la cote du livre
     * @return l'historique trié du plus récent au plus ancien
     */
    List<EmpruntHistorique> findHistoryByCote(String cote);

    /**
     * Retourne les derniers mouvements d'emprunt de la bibliothèque.
     *
     * @param limit nombre maximal d'entrées à retourner
     * @return les mouvements récents
     */
    List<EmpruntHistorique> findRecentHistory(int limit);

    /**
     * Compte le nombre d'entrées d'historique associées à une cote.
     *
     * @param cote la cote du livre
     * @return le nombre d'entrées d'historique
     */
    int countHistoryByCote(String cote);
}
