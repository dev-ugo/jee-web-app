package com.s4m.jee.studentmanagement.domain;

import java.math.BigDecimal;

/**
 * Agrège les indicateurs globaux affichés dans le tableau de bord administrateur.
 */
public class DashboardStats {

    private int totalStudents;
    private int housedStudents;
    private int totalRooms;
    private int totalRoomCapacity;
    private int occupiedRooms;
    private int totalBooks;
    private int borrowedBooks;
    private int totalUvs;
    private int totalUvCapacity;
    private int totalEnrollments;
    private int validatedEnrollments;
    private BigDecimal averageGrade;
    private int totalUsers;
    private int adminUsers;

    /**
     * Crée une instance de statistiques initialisée à zéro.
     */
    public DashboardStats() {
    }

    /**
     * Retourne le nombre total d'élèves.
     *
     * @return le nombre d'élèves
     */
    public int getTotalStudents() {
        return totalStudents;
    }

    /**
     * Définit le nombre total d'élèves.
     *
     * @param totalStudents le nombre d'élèves
     */
    public void setTotalStudents(int totalStudents) {
        this.totalStudents = totalStudents;
    }

    /**
     * Retourne le nombre d'élèves actuellement logés dans une chambre.
     *
     * @return le nombre d'élèves logés
     */
    public int getHousedStudents() {
        return housedStudents;
    }

    /**
     * Définit le nombre d'élèves logés.
     *
     * @param housedStudents le nombre d'élèves logés
     */
    public void setHousedStudents(int housedStudents) {
        this.housedStudents = housedStudents;
    }

    /**
     * Retourne le nombre total de chambres.
     *
     * @return le nombre de chambres
     */
    public int getTotalRooms() {
        return totalRooms;
    }

    /**
     * Définit le nombre total de chambres.
     *
     * @param totalRooms le nombre de chambres
     */
    public void setTotalRooms(int totalRooms) {
        this.totalRooms = totalRooms;
    }

    /**
     * Retourne la capacité cumulée de toutes les chambres.
     *
     * @return le nombre total de places
     */
    public int getTotalRoomCapacity() {
        return totalRoomCapacity;
    }

    /**
     * Définit la capacité cumulée des chambres.
     *
     * @param totalRoomCapacity le nombre total de places
     */
    public void setTotalRoomCapacity(int totalRoomCapacity) {
        this.totalRoomCapacity = totalRoomCapacity;
    }

    /**
     * Retourne le nombre de chambres ayant au moins un occupant.
     *
     * @return le nombre de chambres occupées
     */
    public int getOccupiedRooms() {
        return occupiedRooms;
    }

    /**
     * Définit le nombre de chambres occupées.
     *
     * @param occupiedRooms le nombre de chambres occupées
     */
    public void setOccupiedRooms(int occupiedRooms) {
        this.occupiedRooms = occupiedRooms;
    }

    /**
     * Calcule le taux d'occupation des places en pourcentage (0 à 100).
     *
     * @return le pourcentage d'occupation des chambres
     */
    public int getRoomOccupancyPercent() {
        if (totalRoomCapacity <= 0) {
            return 0;
        }
        return Math.min(100, (int) Math.round((housedStudents * 100.0) / totalRoomCapacity));
    }

    /**
     * Retourne le nombre total de livres.
     *
     * @return le nombre de livres
     */
    public int getTotalBooks() {
        return totalBooks;
    }

    /**
     * Définit le nombre total de livres.
     *
     * @param totalBooks le nombre de livres
     */
    public void setTotalBooks(int totalBooks) {
        this.totalBooks = totalBooks;
    }

    /**
     * Retourne le nombre de livres actuellement empruntés.
     *
     * @return le nombre de livres empruntés
     */
    public int getBorrowedBooks() {
        return borrowedBooks;
    }

    /**
     * Définit le nombre de livres empruntés.
     *
     * @param borrowedBooks le nombre de livres empruntés
     */
    public void setBorrowedBooks(int borrowedBooks) {
        this.borrowedBooks = borrowedBooks;
    }

    /**
     * Retourne le nombre de livres disponibles.
     *
     * @return le nombre de livres disponibles
     */
    public int getAvailableBooks() {
        return Math.max(0, totalBooks - borrowedBooks);
    }

    /**
     * Retourne le nombre total d'Unités de Valeur.
     *
     * @return le nombre d'UV
     */
    public int getTotalUvs() {
        return totalUvs;
    }

    /**
     * Définit le nombre total d'Unités de Valeur.
     *
     * @param totalUvs le nombre d'UV
     */
    public void setTotalUvs(int totalUvs) {
        this.totalUvs = totalUvs;
    }

    /**
     * Retourne la capacité cumulée de toutes les UV.
     *
     * @return la capacité totale des UV
     */
    public int getTotalUvCapacity() {
        return totalUvCapacity;
    }

    /**
     * Définit la capacité cumulée des UV.
     *
     * @param totalUvCapacity la capacité totale des UV
     */
    public void setTotalUvCapacity(int totalUvCapacity) {
        this.totalUvCapacity = totalUvCapacity;
    }

    /**
     * Retourne le nombre total d'inscriptions.
     *
     * @return le nombre d'inscriptions
     */
    public int getTotalEnrollments() {
        return totalEnrollments;
    }

    /**
     * Définit le nombre total d'inscriptions.
     *
     * @param totalEnrollments le nombre d'inscriptions
     */
    public void setTotalEnrollments(int totalEnrollments) {
        this.totalEnrollments = totalEnrollments;
    }

    /**
     * Retourne le nombre d'inscriptions validées.
     *
     * @return le nombre d'inscriptions validées
     */
    public int getValidatedEnrollments() {
        return validatedEnrollments;
    }

    /**
     * Définit le nombre d'inscriptions validées.
     *
     * @param validatedEnrollments le nombre d'inscriptions validées
     */
    public void setValidatedEnrollments(int validatedEnrollments) {
        this.validatedEnrollments = validatedEnrollments;
    }

    /**
     * Retourne la moyenne générale des notes saisies sur 20.
     *
     * @return la moyenne générale ou {@code null} si aucune note n'existe
     */
    public BigDecimal getAverageGrade() {
        return averageGrade;
    }

    /**
     * Définit la moyenne générale des notes.
     *
     * @param averageGrade la moyenne générale
     */
    public void setAverageGrade(BigDecimal averageGrade) {
        this.averageGrade = averageGrade;
    }

    /**
     * Retourne le nombre total de comptes utilisateurs.
     *
     * @return le nombre d'utilisateurs
     */
    public int getTotalUsers() {
        return totalUsers;
    }

    /**
     * Définit le nombre total de comptes utilisateurs.
     *
     * @param totalUsers le nombre d'utilisateurs
     */
    public void setTotalUsers(int totalUsers) {
        this.totalUsers = totalUsers;
    }

    /**
     * Retourne le nombre d'administrateurs.
     *
     * @return le nombre d'administrateurs
     */
    public int getAdminUsers() {
        return adminUsers;
    }

    /**
     * Définit le nombre d'administrateurs.
     *
     * @param adminUsers le nombre d'administrateurs
     */
    public void setAdminUsers(int adminUsers) {
        this.adminUsers = adminUsers;
    }
}
