package com.s4m.jee.studentmanagement.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;

/**
 * Regroupe la fiche complète d'un élève : informations personnelles, chambre affectée,
 * livres empruntés, inscriptions aux UV et moyenne générale calculée.
 */
public class StudentDetail {

    private final Student student;
    private final Chambre chambre;
    private final List<Livre> borrowedBooks;
    private final List<Inscrit> enrollments;
    private final BigDecimal averageGrade;

    /**
     * Construit une vue complète d'un élève et calcule sa moyenne des notes renseignées.
     *
     * @param student l'élève principal
     * @param chambre la chambre affectée ou {@code null}
     * @param borrowedBooks les livres actuellement empruntés par cet élève
     * @param enrollments les inscriptions aux UV de cet élève
     */
    public StudentDetail(Student student, Chambre chambre, List<Livre> borrowedBooks, List<Inscrit> enrollments) {
        this.student = student;
        this.chambre = chambre;
        this.borrowedBooks = borrowedBooks != null ? borrowedBooks : Collections.emptyList();
        this.enrollments = enrollments != null ? enrollments : Collections.emptyList();
        this.averageGrade = computeAverage(this.enrollments);
    }

    private static BigDecimal computeAverage(List<Inscrit> items) {
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        for (Inscrit item : items) {
            if (item.getNote() != null && !Inscrit.STATUS_ANNULE.equals(item.getStatut())) {
                sum = sum.add(item.getNote());
                count++;
            }
        }
        if (count == 0) {
            return null;
        }
        return sum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    /**
     * Retourne l'élève concerné.
     *
     * @return l'élève
     */
    public Student getStudent() {
        return student;
    }

    /**
     * Retourne la chambre affectée à l'élève.
     *
     * @return la chambre ou {@code null}
     */
    public Chambre getChambre() {
        return chambre;
    }

    /**
     * Retourne les livres actuellement empruntés par l'élève.
     *
     * @return la liste des livres empruntés
     */
    public List<Livre> getBorrowedBooks() {
        return borrowedBooks;
    }

    /**
     * Retourne les inscriptions aux UV de l'élève.
     *
     * @return la liste des inscriptions
     */
    public List<Inscrit> getEnrollments() {
        return enrollments;
    }

    /**
     * Retourne la moyenne générale calculée sur les UV notées.
     *
     * @return la moyenne sur 20 ou {@code null} si aucune note n'est renseignée
     */
    public BigDecimal getAverageGrade() {
        return averageGrade;
    }
}
