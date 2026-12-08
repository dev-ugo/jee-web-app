package com.s4m.jee.studentmanagement.domain;

import java.math.BigDecimal;

/**
 * Représente une chambre de résidence universitaire pouvant accueillir un ou plusieurs élèves.
 * <p>
 * Conserve la compatibilité avec les attributs d'origine ({@code no}, {@code num}, {@code prix})
 * tout en gérant la capacité maximale, le bâtiment et le nombre d'occupants courants.
 * </p>
 */
public class Chambre {

    private int no;
    private Integer num;
    private String studentNumber;
    private BigDecimal prix;
    private int capacite;
    private String batiment;
    private int occupantsCount;

    /**
     * Crée une chambre vide avec une capacité par défaut de 1 place.
     */
    public Chambre() {
        this.capacite = 1;
        this.prix = BigDecimal.ZERO;
    }

    /**
     * Crée une chambre à partir des attributs de base.
     *
     * @param no le numéro unique de la chambre
     * @param num l'identifiant numérique éventuel de l'occupant principal
     * @param prix le loyer mensuel de la chambre
     */
    public Chambre(int no, Integer num, BigDecimal prix) {
        this(no, num, num != null ? String.valueOf(num) : null, prix, 1, "");
    }

    /**
     * Crée une chambre complète avec sa capacité et son bâtiment.
     *
     * @param no le numéro unique de la chambre
     * @param num l'identifiant numérique éventuel de l'occupant principal
     * @param studentNumber le numéro alphanumérique éventuel de l'occupant principal
     * @param prix le loyer mensuel de la chambre
     * @param capacite la capacité maximale d'accueil (au moins 1)
     * @param batiment le nom ou libellé du bâtiment
     */
    public Chambre(int no, Integer num, String studentNumber, BigDecimal prix, int capacite, String batiment) {
        this.no = no;
        this.num = num;
        this.studentNumber = studentNumber;
        this.prix = prix != null ? prix : BigDecimal.ZERO;
        this.capacite = Math.max(1, capacite);
        this.batiment = batiment != null ? batiment : "";
    }

    /**
     * Retourne le numéro unique de la chambre.
     *
     * @return le numéro de chambre
     */
    public int getNo() {
        return no;
    }

    /**
     * Définit le numéro unique de la chambre.
     *
     * @param no le numéro de chambre
     */
    public void setNo(int no) {
        this.no = no;
    }

    /**
     * Retourne l'identifiant numérique éventuel de l'occupant principal.
     *
     * @return l'identifiant numérique ou {@code null}
     */
    public Integer getNum() {
        return num;
    }

    /**
     * Définit l'identifiant numérique éventuel de l'occupant principal.
     *
     * @param num l'identifiant numérique ou {@code null}
     */
    public void setNum(Integer num) {
        this.num = num;
    }

    /**
     * Retourne le numéro alphanumérique éventuel de l'occupant principal.
     *
     * @return le numéro d'élève ou {@code null}
     */
    public String getStudentNumber() {
        return studentNumber;
    }

    /**
     * Définit le numéro alphanumérique éventuel de l'occupant principal.
     *
     * @param studentNumber le numéro d'élève ou {@code null}
     */
    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    /**
     * Retourne le loyer mensuel de la chambre.
     *
     * @return le prix de la chambre
     */
    public BigDecimal getPrix() {
        return prix;
    }

    /**
     * Définit le loyer mensuel de la chambre.
     *
     * @param prix le prix de la chambre
     */
    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    /**
     * Retourne la capacité maximale d'accueil de la chambre.
     *
     * @return le nombre maximal d'occupants
     */
    public int getCapacite() {
        return capacite;
    }

    /**
     * Définit la capacité maximale d'accueil de la chambre.
     *
     * @param capacite le nombre maximal d'occupants
     */
    public void setCapacite(int capacite) {
        this.capacite = capacite;
    }

    /**
     * Retourne le bâtiment dans lequel se situe la chambre.
     *
     * @return le nom du bâtiment
     */
    public String getBatiment() {
        return batiment;
    }

    /**
     * Définit le bâtiment dans lequel se situe la chambre.
     *
     * @param batiment le nom du bâtiment
     */
    public void setBatiment(String batiment) {
        this.batiment = batiment;
    }

    /**
     * Retourne le nombre actuel d'occupants affectés à la chambre.
     *
     * @return le nombre d'occupants
     */
    public int getOccupantsCount() {
        return occupantsCount;
    }

    /**
     * Définit le nombre actuel d'occupants affectés à la chambre.
     *
     * @param occupantsCount le nombre d'occupants
     */
    public void setOccupantsCount(int occupantsCount) {
        this.occupantsCount = occupantsCount;
    }

    /**
     * Retourne le nombre de places encore disponibles dans la chambre.
     *
     * @return le nombre de places libres (jamais négatif)
     */
    public int getAvailablePlaces() {
        return Math.max(0, capacite - occupantsCount);
    }

    /**
     * Indique si la chambre a atteint sa capacité maximale.
     *
     * @return {@code true} si aucune place n'est disponible
     */
    public boolean isFull() {
        return occupantsCount >= capacite;
    }

    /**
     * Indique si la chambre est actuellement libre (aucun occupant).
     *
     * @return {@code true} si la chambre ne compte aucun occupant
     */
    public boolean isEmpty() {
        return occupantsCount == 0;
    }

    @Override
    public String toString() {
        return "Chambre [no=" + no + ", batiment=" + batiment + ", prix=" + prix
                + ", occupation=" + occupantsCount + "/" + capacite + "]";
    }
}
