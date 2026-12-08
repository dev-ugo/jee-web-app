package com.s4m.jee.studentmanagement.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Représente l'inscription d'un élève à une Unité de Valeur (relation N-N entre {@link Student} et {@link UV}).
 * <p>
 * Conserve la compatibilité avec les attributs d'origine ({@code code}, {@code num}, {@code note})
 * tout en gérant la clé étrangère alphanumérique {@code studentNumber}, le statut pédagogique
 * ({@code INSCRIT}, {@code VALIDE}, {@code AJOURNE}, {@code ANNULE}) et la date d'inscription.
 * </p>
 */
public class Inscrit {

    /** Statut d'une inscription en cours sans résultat final. */
    public static final String STATUS_INSCRIT = "INSCRIT";
    /** Statut d'une UV validée (note supérieure ou égale à 10/20). */
    public static final String STATUS_VALIDE = "VALIDE";
    /** Statut d'une UV non validée (note inférieure à 10/20). */
    public static final String STATUS_AJOURNE = "AJOURNE";
    /** Statut d'une inscription annulée. */
    public static final String STATUS_ANNULE = "ANNULE";

    private String code;
    private int num;
    private String studentNumber;
    private String studentName;
    private String uvIntitule;
    private BigDecimal note;
    private String statut;
    private LocalDate dateInscription;

    /**
     * Crée une inscription vide avec le statut {@link #STATUS_INSCRIT}.
     */
    public Inscrit() {
        this.statut = STATUS_INSCRIT;
        this.dateInscription = LocalDate.now();
    }

    /**
     * Crée une inscription à partir des attributs de base.
     *
     * @param code le code de l'UV
     * @param num l'identifiant numérique de l'élève
     * @param note la note sur 20 (peut être {@code null})
     */
    public Inscrit(String code, int num, BigDecimal note) {
        this(code, num, String.valueOf(num), note, STATUS_INSCRIT, LocalDate.now());
    }

    /**
     * Crée une inscription complète.
     *
     * @param code le code de l'UV
     * @param num l'identifiant numérique éventuel de l'élève
     * @param studentNumber le numéro unique de l'élève
     * @param note la note sur 20 ou {@code null}
     * @param statut le statut pédagogique
     * @param dateInscription la date d'inscription
     */
    public Inscrit(String code, int num, String studentNumber, BigDecimal note, String statut,
            LocalDate dateInscription) {
        this.code = code;
        this.num = num;
        this.studentNumber = studentNumber;
        this.note = note;
        this.statut = statut != null && !statut.isBlank() ? statut : STATUS_INSCRIT;
        this.dateInscription = dateInscription != null ? dateInscription : LocalDate.now();
    }

    /**
     * Retourne le code de l'UV associée.
     *
     * @return le code de l'UV
     */
    public String getCode() {
        return code;
    }

    /**
     * Définit le code de l'UV associée.
     *
     * @param code le code de l'UV
     */
    public void setCode(String code) {
        this.code = code;
    }

    /**
     * Retourne l'identifiant numérique éventuel de l'élève.
     *
     * @return l'identifiant numérique
     */
    public int getNum() {
        return num;
    }

    /**
     * Définit l'identifiant numérique éventuel de l'élève.
     *
     * @param num l'identifiant numérique
     */
    public void setNum(int num) {
        this.num = num;
    }

    /**
     * Retourne le numéro unique de l'élève inscrit.
     *
     * @return le numéro d'élève
     */
    public String getStudentNumber() {
        return studentNumber;
    }

    /**
     * Définit le numéro unique de l'élève inscrit.
     *
     * @param studentNumber le numéro d'élève
     */
    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    /**
     * Retourne le nom de l'élève (résolu par jointure SQL).
     *
     * @return le nom de l'élève
     */
    public String getStudentName() {
        return studentName;
    }

    /**
     * Définit le nom de l'élève.
     *
     * @param studentName le nom de l'élève
     */
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    /**
     * Retourne l'intitulé de l'UV (résolu par jointure SQL).
     *
     * @return l'intitulé de l'UV
     */
    public String getUvIntitule() {
        return uvIntitule;
    }

    /**
     * Définit l'intitulé de l'UV.
     *
     * @param uvIntitule l'intitulé de l'UV
     */
    public void setUvIntitule(String uvIntitule) {
        this.uvIntitule = uvIntitule;
    }

    /**
     * Retourne la note obtenue sur 20.
     *
     * @return la note ou {@code null} si non évaluée
     */
    public BigDecimal getNote() {
        return note;
    }

    /**
     * Définit la note obtenue sur 20.
     *
     * @param note la note ou {@code null}
     */
    public void setNote(BigDecimal note) {
        this.note = note;
    }

    /**
     * Retourne le statut de l'inscription.
     *
     * @return le statut ({@code INSCRIT}, {@code VALIDE}, {@code AJOURNE} ou {@code ANNULE})
     */
    public String getStatut() {
        return statut;
    }

    /**
     * Définit le statut de l'inscription.
     *
     * @param statut le statut pédagogique
     */
    public void setStatut(String statut) {
        this.statut = statut;
    }

    /**
     * Retourne la date d'inscription à l'UV.
     *
     * @return la date d'inscription
     */
    public LocalDate getDateInscription() {
        return dateInscription;
    }

    /**
     * Définit la date d'inscription à l'UV.
     *
     * @param dateInscription la date d'inscription
     */
    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }

    @Override
    public String toString() {
        return "Inscrit [code=" + code + ", studentNumber=" + studentNumber
                + ", note=" + note + ", statut=" + statut + "]";
    }
}
