package com.s4m.jee.studentmanagement.service;

import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.Student;
import com.s4m.jee.studentmanagement.domain.StudentDetail;

/**
 * Contrat métier de gestion des élèves : CRUD complet, recherche/tri, affectation de chambre
 * et gestion des cascades de mise à jour et de suppression.
 */
public interface StudentService {

    /**
     * Recherche et trie les élèves selon un mot-clé, un filtre de chambre et un critère de tri.
     *
     * @param keyword recherche libre sur le numéro, le nom ou l'adresse
     * @param roomFilter numéro de chambre ({@code -1} pour sans chambre, {@code null} pour tous)
     * @param sortBy colonne de tri ({@code num}, {@code nom}, {@code age}, {@code no})
     * @param sortDir direction ({@code asc} ou {@code desc})
     * @return la liste correspondante
     */
    List<Student> searchAndSort(String keyword, Integer roomFilter, String sortBy, String sortDir);

    /**
     * Retourne la liste complète des élèves.
     *
     * @return tous les élèves triés par numéro
     */
    List<Student> findAll();

    /**
     * Recherche un élève par son numéro unique.
     *
     * @param number le numéro de l'élève
     * @return l'élève s'il existe
     */
    Optional<Student> findByNumber(String number);

    /**
     * Charge la fiche détaillée d'un élève (chambre, livres empruntés, UV inscrites et moyenne).
     *
     * @param number le numéro de l'élève
     * @return le détail complet si l'élève existe
     */
    Optional<StudentDetail> findDetail(String number);

    /**
     * Crée un nouvel élève après validation des champs et vérification de la capacité de la chambre.
     *
     * @param student l'élève à créer
     */
    void createStudent(Student student);

    /**
     * Met à jour un élève existant, y compris son numéro (propagation en cascade vers les livres
     * et les inscriptions) et son éventuel changement de chambre.
     *
     * @param originalNumber le numéro actuel de l'élève
     * @param updated les nouvelles données de l'élève
     * @return le rapport de propagation en cascade
     */
    CascadeReport updateStudent(String originalNumber, Student updated);

    /**
     * Supprime un élève avec restitution automatique de ses livres, libération de sa chambre
     * et suppression en cascade de ses inscriptions aux UV.
     *
     * @param number le numéro de l'élève à supprimer
     * @return le rapport détaillant les opérations de cascade effectuées
     */
    CascadeReport deleteStudent(String number);
}
