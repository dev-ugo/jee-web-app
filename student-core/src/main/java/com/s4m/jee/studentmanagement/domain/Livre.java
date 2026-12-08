package com.s4m.jee.studentmanagement.domain;

import java.time.LocalDate;

/**
 * Représente un livre de la bibliothèque de l'établissement et son état d'emprunt.
 * <p>
 * Conserve la compatibilité avec les attributs d'origine ({@code cote}, {@code num},
 * {@code titre}, {@code datepret}) tout en reliant l'emprunt au numéro alphanumérique
 * d'un élève ({@code eleve.num}).
 * </p>
 */
public class Livre {

    private String cote;
    private Integer num;
    private String studentNumber;
    private String borrowerName;
    private String titre;
    private String auteur;
    private LocalDate datepret;

    /**
     * Crée un livre vide.
     */
    public Livre() {
    }

    /**
     * Crée un livre à partir des attributs de base.
     *
     * @param cote la cote unique du livre
     * @param num l'identifiant numérique éventuel de l'emprunteur
     * @param titre le titre du livre
     * @param datepret la date d'emprunt courante ou {@code null} si disponible
     */
    public Livre(String cote, Integer num, String titre, LocalDate datepret) {
        this(cote, num, num != null ? String.valueOf(num) : null, titre, "", datepret);
    }

    /**
     * Crée un livre complet.
     *
     * @param cote la cote unique du livre
     * @param num l'identifiant numérique éventuel de l'emprunteur
     * @param studentNumber le numéro alphanumérique de l'emprunteur ou {@code null}
     * @param titre le titre du livre
     * @param auteur le nom de l'auteur
     * @param datepret la date d'emprunt ou {@code null} si le livre est disponible
     */
    public Livre(String cote, Integer num, String studentNumber, String titre, String auteur, LocalDate datepret) {
        this.cote = cote;
        this.num = num;
        this.studentNumber = studentNumber;
        this.titre = titre;
        this.auteur = auteur != null ? auteur : "";
        this.datepret = datepret;
    }

    /**
     * Retourne la cote unique du livre.
     *
     * @return la cote du livre
     */
    public String getCote() {
        return cote;
    }

    /**
     * Définit la cote unique du livre.
     *
     * @param cote la cote du livre
     */
    public void setCote(String cote) {
        this.cote = cote;
    }

    /**
     * Retourne l'identifiant numérique éventuel de l'emprunteur.
     *
     * @return l'identifiant numérique ou {@code null}
     */
    public Integer getNum() {
        return num;
    }

    /**
     * Définit l'identifiant numérique éventuel de l'emprunteur.
     *
     * @param num l'identifiant numérique ou {@code null}
     */
    public void setNum(Integer num) {
        this.num = num;
    }

    /**
     * Retourne le numéro de l'élève emprunteur, ou {@code null} si disponible.
     *
     * @return le numéro d'élève emprunteur ou {@code null}
     */
    public String getStudentNumber() {
        return studentNumber;
    }

    /**
     * Définit le numéro de l'élève emprunteur.
     *
     * @param studentNumber le numéro d'élève ou {@code null}
     */
    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    /**
     * Retourne le nom complet de l'élève emprunteur (résolu par jointure SQL).
     *
     * @return le nom de l'emprunteur ou {@code null}
     */
    public String getBorrowerName() {
        return borrowerName;
    }

    /**
     * Définit le nom complet de l'élève emprunteur.
     *
     * @param borrowerName le nom de l'emprunteur ou {@code null}
     */
    public void setBorrowerName(String borrowerName) {
        this.borrowerName = borrowerName;
    }

    /**
     * Retourne le titre du livre.
     *
     * @return le titre du livre
     */
    public String getTitre() {
        return titre;
    }

    /**
     * Définit le titre du livre.
     *
     * @param titre le titre du livre
     */
    public void setTitre(String titre) {
        this.titre = titre;
    }

    /**
     * Retourne l'auteur du livre.
     *
     * @return l'auteur du livre
     */
    public String getAuteur() {
        return auteur;
    }

    /**
     * Définit l'auteur du livre.
     *
     * @param auteur l'auteur du livre
     */
    public void setAuteur(String auteur) {
        this.auteur = auteur;
    }

    /**
     * Retourne la date d'emprunt courante.
     *
     * @return la date de prêt ou {@code null} si le livre est disponible
     */
    public LocalDate getDatepret() {
        return datepret;
    }

    /**
     * Définit la date d'emprunt courante.
     *
     * @param datepret la date de prêt ou {@code null}
     */
    public void setDatepret(LocalDate datepret) {
        this.datepret = datepret;
    }

    /**
     * Indique si le livre est actuellement disponible à l'emprunt.
     *
     * @return {@code true} si aucun élève n'emprunte actuellement ce livre
     */
    public boolean isDisponible() {
        return studentNumber == null || studentNumber.isBlank();
    }

    @Override
    public String toString() {
        return "Livre [cote=" + cote + ", titre=" + titre + ", disponible=" + isDisponible() + "]";
    }
}
