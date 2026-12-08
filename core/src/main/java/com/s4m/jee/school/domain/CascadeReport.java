package com.s4m.jee.school.domain;

/**
 * Summarizes the cascade propagation impact of an update or delete operation.
 */
public class CascadeReport {

    private final String operation;
    private final String targetLabel;
    private final int affectedStudents;
    private final int affectedBooks;
    private final int affectedEnrollments;
    private final int affectedLoanHistory;
    private final String summary;

    /**
     * Creates a cascade report.
     *
     * @param operation the operation type ({@code UPDATE} or {@code DELETE})
     * @param targetLabel the identifier or label of the target entity
     * @param affectedStudents number of students impacted in cascade
     * @param affectedBooks number of books released or updated in cascade
     * @param affectedEnrollments number of enrollments deleted or updated in cascade
     * @param affectedLoanHistory number of loan history rows impacted in cascade
     * @param summary human-readable summary message for the UI
     */
    public CascadeReport(String operation, String targetLabel, int affectedStudents, int affectedBooks,
            int affectedEnrollments, int affectedLoanHistory, String summary) {
        this.operation = operation;
        this.targetLabel = targetLabel;
        this.affectedStudents = affectedStudents;
        this.affectedBooks = affectedBooks;
        this.affectedEnrollments = affectedEnrollments;
        this.affectedLoanHistory = affectedLoanHistory;
        this.summary = summary;
    }

    /**
     * Returns the operation type.
     *
     * @return the operation type
     */
    public String getOperation() {
        return operation;
    }

    /**
     * Returns the target entity label.
     *
     * @return the target entity label
     */
    public String getTargetLabel() {
        return targetLabel;
    }

    /**
     * Returns the number of impacted students.
     *
     * @return number of impacted students
     */
    public int getAffectedStudents() {
        return affectedStudents;
    }

    /**
     * Returns the number of impacted books.
     *
     * @return number of impacted books
     */
    public int getAffectedBooks() {
        return affectedBooks;
    }

    /**
     * Returns the number of impacted enrollments.
     *
     * @return number of impacted enrollments
     */
    public int getAffectedEnrollments() {
        return affectedEnrollments;
    }

    /**
     * Returns the number of impacted loan history entries.
     *
     * @return number of impacted loan history entries
     */
    public int getAffectedLoanHistory() {
        return affectedLoanHistory;
    }

    /**
     * Returns the human-readable summary message.
     *
     * @return human-readable summary message
     */
    public String getSummary() {
        return summary;
    }
}
