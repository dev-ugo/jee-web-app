package com.s4m.jee.studentmanagement.service;

import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.Chambre;
import com.s4m.jee.studentmanagement.domain.Student;

/**
 * Contrat métier de gestion des chambres : CRUD, contrôle de capacité, affectation/libération
 * d'élèves et propagation en cascade lors d'un renommage ou d'une suppression.
 */
public interface ChambreService {

    /**
     * Retourne toutes les chambres avec leur taux d'occupation courant.
     *
     * @return la liste des chambres
     */
    List<Chambre> findAll();

    /**
     * Recherche une chambre par son numéro.
     *
     * @param no le numéro de chambre
     * @return la chambre si elle existe
     */
    Optional<Chambre> findByNo(int no);

    /**
     * Retourne les élèves actuellement logés dans une chambre.
     *
     * @param no le numéro de chambre
     * @return la liste des occupants
     */
    List<Student> findOccupants(int no);

    /**
     * Crée une nouvelle chambre après validation du numéro, du loyer et de la capacité.
     *
     * @param chambre la chambre à créer
     */
    void createChambre(Chambre chambre);

    /**
     * Modifie une chambre, y compris son numéro (propagation {@code ON UPDATE CASCADE} vers {@code eleve.no}).
     *
     * @param originalNo le numéro actuel de la chambre
     * @param updated les nouvelles valeurs
     * @return le rapport de propagation en cascade
     */
    CascadeReport updateChambre(int originalNo, Chambre updated);

    /**
     * Supprime une chambre et libère en cascade tous ses occupants ({@code ON DELETE SET NULL}).
     *
     * @param no le numéro de la chambre à supprimer
     * @return le rapport de cascade
     */
    CascadeReport deleteChambre(int no);

    /**
     * Affecte ou transfère un élève vers une chambre donnée en vérifiant la capacité et l'absence
     * de double affectation.
     *
     * @param roomNo le numéro de chambre cible
     * @param studentNumber le numéro de l'élève
     */
    void assignStudent(int roomNo, String studentNumber);

    /**
     * Libère la chambre occupée par un élève donné.
     *
     * @param studentNumber le numéro de l'élève
     */
    void releaseStudent(String studentNumber);
}
