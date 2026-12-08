package com.s4m.jee.studentmanagement.persistence;

import java.util.List;
import com.s4m.jee.studentmanagement.domain.Student;

/**
 * Interface d'accès aux données pour l'entité {@link Student}, incluant la recherche
 * multicritères, le tri et la mise à jour en cascade de la clé primaire.
 */
public interface StudentRepository extends GenericDao<Student, String> {

    /**
     * Recherche et trie les élèves selon un mot-clé (numéro, nom ou adresse) et un filtre de chambre.
     *
     * @param keyword texte de recherche facultatif
     * @param roomFilter numéro de chambre facultatif ({@code -1} pour les élèves sans chambre, {@code null} pour tous)
     * @param sortBy colonne de tri ({@code num}, {@code nom}, {@code age}, {@code no})
     * @param sortDir direction ({@code asc} ou {@code desc})
     * @return la liste filtrée et triée des élèves
     */
    List<Student> searchAndSort(String keyword, Integer roomFilter, String sortBy, String sortDir);

    /**
     * Retourne tous les élèves affectés à une chambre donnée.
     *
     * @param roomNumber le numéro de chambre
     * @return la liste des occupants
     */
    List<Student> findByRoomNumber(int roomNumber);

    /**
     * Retourne les élèves qui ne sont affectés à aucune chambre.
     *
     * @return la liste des élèves sans chambre
     */
    List<Student> findUnassigned();

    /**
     * Met à jour un élève, y compris un éventuel renommage de son numéro propagé en cascade.
     *
     * @param originalNumber le numéro actuel en base
     * @param updated les nouvelles valeurs de l'élève
     * @return {@code true} si l'élève a été mis à jour
     */
    boolean update(String originalNumber, Student updated);

    /**
     * Affecte ou libère la chambre d'un élève.
     *
     * @param studentNumber le numéro de l'élève
     * @param roomNumber le nouveau numéro de chambre, ou {@code null} pour libérer
     * @return {@code true} si la mise à jour a réussi
     */
    boolean updateRoom(String studentNumber, Integer roomNumber);

    /**
     * Compte les occupants actuels d'une chambre donnée.
     *
     * @param roomNumber le numéro de chambre
     * @return le nombre d'élèves logés dans cette chambre
     */
    int countByRoomNumber(int roomNumber);
}
