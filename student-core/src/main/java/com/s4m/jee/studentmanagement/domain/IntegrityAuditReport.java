package com.s4m.jee.studentmanagement.domain;

import java.util.List;

/**
 * Regroupe les résultats d'un audit d'intégrité référentielle exécuté en temps réel sur la base.
 */
public class IntegrityAuditReport {

    private final int orphanStudentRooms;
    private final int orphanBookBorrowers;
    private final int orphanEnrollmentStudents;
    private final int orphanEnrollmentUvs;
    private final int overCapacityRooms;
    private final int overCapacityUvs;
    private final List<CascadeRule> configuredRules;

    /**
     * Crée un rapport d'audit d'intégrité référentielle.
     *
     * @param orphanStudentRooms nombre d'élèves pointant vers une chambre inexistante
     * @param orphanBookBorrowers nombre de livres pointant vers un élève inexistant
     * @param orphanEnrollmentStudents nombre d'inscriptions sans élève correspondant
     * @param orphanEnrollmentUvs nombre d'inscriptions sans UV correspondante
     * @param overCapacityRooms nombre de chambres dépassant leur capacité
     * @param overCapacityUvs nombre d'UV dépassant leur capacité
     * @param configuredRules liste des règles de cascade déclarées dans le modèle
     */
    public IntegrityAuditReport(int orphanStudentRooms, int orphanBookBorrowers,
            int orphanEnrollmentStudents, int orphanEnrollmentUvs, int overCapacityRooms,
            int overCapacityUvs, List<CascadeRule> configuredRules) {
        this.orphanStudentRooms = orphanStudentRooms;
        this.orphanBookBorrowers = orphanBookBorrowers;
        this.orphanEnrollmentStudents = orphanEnrollmentStudents;
        this.orphanEnrollmentUvs = orphanEnrollmentUvs;
        this.overCapacityRooms = overCapacityRooms;
        this.overCapacityUvs = overCapacityUvs;
        this.configuredRules = configuredRules;
    }

    /**
     * Indique si la base est parfaitement cohérente (aucune anomalie détectée).
     *
     * @return {@code true} si tous les compteurs d'anomalies valent zéro
     */
    public boolean isHealthy() {
        return orphanStudentRooms == 0
                && orphanBookBorrowers == 0
                && orphanEnrollmentStudents == 0
                && orphanEnrollmentUvs == 0
                && overCapacityRooms == 0
                && overCapacityUvs == 0;
    }

    /**
     * Retourne le nombre d'élèves liés à une chambre inexistante.
     *
     * @return le compteur d'orphelins chambre
     */
    public int getOrphanStudentRooms() {
        return orphanStudentRooms;
    }

    /**
     * Retourne le nombre de livres liés à un élève inexistant.
     *
     * @return le compteur d'orphelins livre
     */
    public int getOrphanBookBorrowers() {
        return orphanBookBorrowers;
    }

    /**
     * Retourne le nombre d'inscriptions sans élève valide.
     *
     * @return le compteur d'inscriptions orphelines côté élève
     */
    public int getOrphanEnrollmentStudents() {
        return orphanEnrollmentStudents;
    }

    /**
     * Retourne le nombre d'inscriptions sans UV valide.
     *
     * @return le compteur d'inscriptions orphelines côté UV
     */
    public int getOrphanEnrollmentUvs() {
        return orphanEnrollmentUvs;
    }

    /**
     * Retourne le nombre de chambres en surcapacité.
     *
     * @return le compteur de chambres en surcapacité
     */
    public int getOverCapacityRooms() {
        return overCapacityRooms;
    }

    /**
     * Retourne le nombre d'UV en surcapacité.
     *
     * @return le compteur d'UV en surcapacité
     */
    public int getOverCapacityUvs() {
        return overCapacityUvs;
    }

    /**
     * Retourne la liste des règles de cascade documentées et appliquées.
     *
     * @return la liste des règles de cascade
     */
    public List<CascadeRule> getConfiguredRules() {
        return configuredRules;
    }
}
