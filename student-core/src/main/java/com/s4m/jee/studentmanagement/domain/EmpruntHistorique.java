package com.s4m.jee.studentmanagement.domain;

import java.time.LocalDate;

/**
 * Représente une entrée d'historique d'emprunt et de retour d'un livre de la bibliothèque.
 */
public class EmpruntHistorique {

    private int id;
    private String cote;
    private String livreTitre;
    private String studentNumber;
    private String studentNameSnapshot;
    private LocalDate dateEmprunt;
    private LocalDate dateRetour;

    /**
     * Crée un enregistrement d'historique vide.
     */
    public EmpruntHistorique() {
    }

    /**
     * Crée un enregistrement complet d'historique d'emprunt.
     *
     * @param id l'identifiant technique de l'historique
     * @param cote la cote du livre concerné
     * @param livreTitre le titre du livre (résolu par jointure)
     * @param studentNumber le numéro de l'élève emprunteur (peut être {@code null} après suppression)
     * @param studentNameSnapshot le nom de l'élève au moment de l'emprunt
     * @param dateEmprunt la date de début d'emprunt
     * @param dateRetour la date de retour effectif, ou {@code null} si l'emprunt est en cours
     */
    public EmpruntHistorique(int id, String cote, String livreTitre, String studentNumber,
            String studentNameSnapshot, LocalDate dateEmprunt, LocalDate dateRetour) {
        this.id = id;
        this.cote = cote;
        this.livreTitre = livreTitre;
        this.studentNumber = studentNumber;
        this.studentNameSnapshot = studentNameSnapshot;
        this.dateEmprunt = dateEmprunt;
        this.dateRetour = dateRetour;
    }

    /**
     * Retourne l'identifiant technique de l'historique.
     *
     * @return l'identifiant
     */
    public int getId() {
        return id;
    }

    /**
     * Définit l'identifiant technique de l'historique.
     *
     * @param id l'identifiant
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Retourne la cote du livre.
     *
     * @return la cote du livre
     */
    public String getCote() {
        return cote;
    }

    /**
     * Définit la cote du livre.
     *
     * @param cote la cote du livre
     */
    public void setCote(String cote) {
        this.cote = cote;
    }

    /**
     * Retourne le titre du livre.
     *
     * @return le titre du livre
     */
    public String getLivreTitre() {
        return livreTitre;
    }

    /**
     * Définit le titre du livre.
     *
     * @param livreTitre le titre du livre
     */
    public void setLivreTitre(String livreTitre) {
        this.livreTitre = livreTitre;
    }

    /**
     * Retourne le numéro d'élève emprunteur.
     *
     * @return le numéro d'élève ou {@code null}
     */
    public String getStudentNumber() {
        return studentNumber;
    }

    /**
     * Définit le numéro d'élève emprunteur.
     *
     * @param studentNumber le numéro d'élève ou {@code null}
     */
    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    /**
     * Retourne le nom de l'élève conservé au moment du prêt.
     *
     * @return le nom de l'emprunteur
     */
    public String getStudentNameSnapshot() {
        return studentNameSnapshot;
    }

    /**
     * Définit le nom de l'élève conservé au moment du prêt.
     *
     * @param studentNameSnapshot le nom de l'emprunteur
     */
    public void setStudentNameSnapshot(String studentNameSnapshot) {
        this.studentNameSnapshot = studentNameSnapshot;
    }

    /**
     * Retourne la date de début d'emprunt.
     *
     * @return la date d'emprunt
     */
    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    /**
     * Définit la date de début d'emprunt.
     *
     * @param dateEmprunt la date d'emprunt
     */
    public void setDateEmprunt(LocalDate dateEmprunt) {
        this.dateEmprunt = dateEmprunt;
    }

    /**
     * Retourne la date de retour du livre.
     *
     * @return la date de retour ou {@code null} si en cours
     */
    public LocalDate getDateRetour() {
        return dateRetour;
    }

    /**
     * Définit la date de retour du livre.
     *
     * @param dateRetour la date de retour ou {@code null}
     */
    public void setDateRetour(LocalDate dateRetour) {
        this.dateRetour = dateRetour;
    }

    /**
     * Indique si cet emprunt est toujours en cours.
     *
     * @return {@code true} si la date de retour n'est pas encore renseignée
     */
    public boolean isEnCours() {
        return dateRetour == null;
    }
}
