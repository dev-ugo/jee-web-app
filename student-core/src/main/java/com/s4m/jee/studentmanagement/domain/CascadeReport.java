package com.s4m.jee.studentmanagement.domain;

/**
 * Résume les effets de propagation en cascade produits par une mise à jour ou une suppression.
 */
public class CascadeReport {

    private final String operation;
    private final String targetLabel;
    private final int updatedStudents;
    private final int releasedBooks;
    private final int deletedEnrollments;
    private final int updatedLoanHistory;
    private final String summary;

    /**
     * Crée un rapport détaillé de cascade.
     *
     * @param operation le type d'opération ({@code UPDATE} ou {@code DELETE})
     * @param targetLabel le libellé de l'entité modifiée ou supprimée
     * @param updatedStudents le nombre d'élèves impactés en cascade
     * @param releasedBooks le nombre de livres restitués ou mis à jour en cascade
     * @param deletedEnrollments le nombre d'inscriptions supprimées ou mises à jour en cascade
     * @param updatedLoanHistory le nombre d'entrées d'historique impactées
     * @param summary le message synthétique lisible par l'utilisateur
     */
    public CascadeReport(String operation, String targetLabel, int updatedStudents, int releasedBooks,
            int deletedEnrollments, int updatedLoanHistory, String summary) {
        this.operation = operation;
        this.targetLabel = targetLabel;
        this.updatedStudents = updatedStudents;
        this.releasedBooks = releasedBooks;
        this.deletedEnrollments = deletedEnrollments;
        this.updatedLoanHistory = updatedLoanHistory;
        this.summary = summary;
    }

    /**
     * Retourne le type d'opération effectuée.
     *
     * @return le type d'opération
     */
    public String getOperation() {
        return operation;
    }

    /**
     * Retourne le libellé de la cible.
     *
     * @return le libellé de l'entité cible
     */
    public String getTargetLabel() {
        return targetLabel;
    }

    /**
     * Retourne le nombre d'élèves impactés.
     *
     * @return le nombre d'élèves impactés
     */
    public int getUpdatedStudents() {
        return updatedStudents;
    }

    /**
     * Retourne le nombre de livres impactés.
     *
     * @return le nombre de livres impactés
     */
    public int getReleasedBooks() {
        return releasedBooks;
    }

    /**
     * Retourne le nombre d'inscriptions impactées.
     *
     * @return le nombre d'inscriptions impactées
     */
    public int getDeletedEnrollments() {
        return deletedEnrollments;
    }

    /**
     * Retourne le nombre d'entrées d'historique impactées.
     *
     * @return le nombre d'historiques impactés
     */
    public int getUpdatedLoanHistory() {
        return updatedLoanHistory;
    }

    /**
     * Retourne le message récapitulatif destiné à l'interface utilisateur.
     *
     * @return le résumé lisible
     */
    public String getSummary() {
        return summary;
    }
}
