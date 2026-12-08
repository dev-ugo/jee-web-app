package com.s4m.jee.studentmanagement.domain;

/**
 * Représente une Unité de Valeur (UV / cours) dispensée dans l'établissement.
 * <p>
 * Conserve la compatibilité avec les attributs d'origine ({@code code}, {@code nbh},
 * {@code coord}) et ajoute l'intitulé, les crédits ECTS, la capacité maximale et le
 * nombre d'inscrits courants.
 * </p>
 */
public class UV {

    private String code;
    private String intitule;
    private Integer nbh;
    private int credits;
    private int capacite;
    private String coord;
    private int enrolledCount;

    /**
     * Crée une UV vide avec des valeurs par défaut.
     */
    public UV() {
        this.nbh = 30;
        this.credits = 3;
        this.capacite = 30;
    }

    /**
     * Crée une UV à partir des attributs de base.
     *
     * @param code le code unique de l'UV (ex. JEE-101)
     * @param nbh le volume horaire en heures
     * @param coord le responsable / coordinateur de l'UV
     */
    public UV(String code, Integer nbh, String coord) {
        this(code, code, nbh, 3, 30, coord);
    }

    /**
     * Crée une UV complète avec toutes ses données métier.
     *
     * @param code le code unique de l'UV
     * @param intitule l'intitulé complet du cours
     * @param nbh le nombre d'heures d'enseignement
     * @param credits le nombre de crédits ECTS
     * @param capacite la capacité maximale d'étudiants inscrits
     * @param coord le nom du responsable pédagogique
     */
    public UV(String code, String intitule, Integer nbh, int credits, int capacite, String coord) {
        this.code = code;
        this.intitule = intitule != null ? intitule : "";
        this.nbh = nbh != null ? nbh : 30;
        this.credits = Math.max(1, credits);
        this.capacite = Math.max(1, capacite);
        this.coord = coord != null ? coord : "";
    }

    /**
     * Retourne le code unique de l'UV.
     *
     * @return le code de l'UV
     */
    public String getCode() {
        return code;
    }

    /**
     * Définit le code unique de l'UV.
     *
     * @param code le code de l'UV
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * Retourne l'intitulé complet de l'UV.
     *
     * @return l'intitulé du cours
     */
    public String getIntitule() {
        return intitule;
    }

    /**
     * Définit l'intitulé complet de l'UV.
     *
     * @param intitule l'intitulé du cours
     */
    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    /**
     * Retourne le volume horaire de l'UV.
     *
     * @return le nombre d'heures
     */
    public Integer getNbh() {
        return nbh;
    }

    /**
     * Définit le volume horaire de l'UV.
     *
     * @param nbh le nombre d'heures
     */
    public void setNbh(Integer nbh) {
        this.nbh = nbh;
    }

    /**
     * Retourne le nombre de crédits ECTS associés à l'UV.
     *
     * @return les crédits ECTS
     */
    public int getCredits() {
        return credits;
    }

    /**
     * Définit le nombre de crédits ECTS associés à l'UV.
     *
     * @param credits les crédits ECTS
     */
    public void setCredits(int credits) {
        this.credits = credits;
    }

    /**
     * Retourne la capacité maximale d'accueil de l'UV.
     *
     * @return la capacité maximale
     */
    public int getCapacite() {
        return capacite;
    }

    /**
     * Définit la capacité maximale d'accueil de l'UV.
     *
     * @param capacite la capacité maximale
     */
    public void setCapacite(int capacite) {
        this.capacite = capacite;
    }

    /**
     * Retourne le nom du responsable / coordinateur pédagogique.
     *
     * @return le responsable de l'UV
     */
    public String getCoord() {
        return coord;
    }

    /**
     * Définit le nom du responsable / coordinateur pédagogique.
     *
     * @param coord le responsable de l'UV
     */
    public void setCoord(String coord) {
        this.coord = coord;
    }

    /**
     * Retourne le nombre actuel d'élèves inscrits à cette UV.
     *
     * @return le nombre d'inscrits
     */
    public int getEnrolledCount() {
        return enrolledCount;
    }

    /**
     * Définit le nombre actuel d'élèves inscrits à cette UV.
     *
     * @param enrolledCount le nombre d'inscrits
     */
    public void setEnrolledCount(int enrolledCount) {
        this.enrolledCount = enrolledCount;
    }

    /**
     * Retourne le nombre de places encore disponibles dans l'UV.
     *
     * @return les places restantes
     */
    public int getAvailablePlaces() {
        return Math.max(0, capacite - enrolledCount);
    }

    /**
     * Indique si l'UV a atteint sa capacité maximale d'inscrits.
     *
     * @return {@code true} si l'UV est complète
     */
    public boolean isFull() {
        return enrolledCount >= capacite;
    }

    @Override
    public String toString() {
        return "UV [code=" + code + ", intitule=" + intitule + ", nbh=" + nbh
                + ", credits=" + credits + ", coord=" + coord + "]";
    }
}
