package com.s4m.jee.school.domain;

/**
 * Defines the academic lifecycle status of a student's course enrollment.
 */
public enum EnrollmentStatus {

    /** Student is currently enrolled without a final result. */
    ENROLLED,

    /** Student passed the course (grade of 10/20 or higher). */
    PASSED,

    /** Student failed the course (grade below 10/20). */
    FAILED,

    /** Enrollment was cancelled and no longer consumes a seat. */
    CANCELLED;

    /**
     * Parses a status string in a case-insensitive manner.
     *
     * @param value the raw status string
     * @return the matching {@link EnrollmentStatus}, or {@code null} if blank or invalid
     */
    public static EnrollmentStatus parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return EnrollmentStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
