package com.s4m.jee.school.domain;

import java.util.List;

/**
 * Holds real-time referential integrity and capacity audit results for the database.
 */
public class IntegrityAuditReport {

    private final int orphanStudentRooms;
    private final int orphanBookBorrowers;
    private final int orphanEnrollmentStudents;
    private final int orphanEnrollmentCourses;
    private final int overCapacityRooms;
    private final int overCapacityCourses;
    private final List<CascadeRule> configuredRules;

    /**
     * Creates an integrity audit report.
     *
     * @param orphanStudentRooms students referencing a missing room
     * @param orphanBookBorrowers books referencing a missing student
     * @param orphanEnrollmentStudents enrollments referencing a missing student
     * @param orphanEnrollmentCourses enrollments referencing a missing course
     * @param overCapacityRooms rooms exceeding their configured capacity
     * @param overCapacityCourses courses exceeding their configured capacity
     * @param configuredRules documented cascade rules active in the schema
     */
    public IntegrityAuditReport(int orphanStudentRooms, int orphanBookBorrowers,
            int orphanEnrollmentStudents, int orphanEnrollmentCourses, int overCapacityRooms,
            int overCapacityCourses, List<CascadeRule> configuredRules) {
        this.orphanStudentRooms = orphanStudentRooms;
        this.orphanBookBorrowers = orphanBookBorrowers;
        this.orphanEnrollmentStudents = orphanEnrollmentStudents;
        this.orphanEnrollmentCourses = orphanEnrollmentCourses;
        this.overCapacityRooms = overCapacityRooms;
        this.overCapacityCourses = overCapacityCourses;
        this.configuredRules = configuredRules;
    }

    /**
     * Returns whether all anomaly counters are zero.
     *
     * @return {@code true} when the database has zero orphans and zero capacity violations
     */
    public boolean isHealthy() {
        return orphanStudentRooms == 0
                && orphanBookBorrowers == 0
                && orphanEnrollmentStudents == 0
                && orphanEnrollmentCourses == 0
                && overCapacityRooms == 0
                && overCapacityCourses == 0;
    }

    /**
     * Returns the count of students referencing a missing room.
     *
     * @return orphan student room count
     */
    public int getOrphanStudentRooms() {
        return orphanStudentRooms;
    }

    /**
     * Returns the count of books referencing a missing student.
     *
     * @return orphan book borrower count
     */
    public int getOrphanBookBorrowers() {
        return orphanBookBorrowers;
    }

    /**
     * Returns the count of enrollments referencing a missing student.
     *
     * @return orphan enrollment student count
     */
    public int getOrphanEnrollmentStudents() {
        return orphanEnrollmentStudents;
    }

    /**
     * Returns the count of enrollments referencing a missing course.
     *
     * @return orphan enrollment course count
     */
    public int getOrphanEnrollmentCourses() {
        return orphanEnrollmentCourses;
    }

    /**
     * Returns the count of rooms exceeding their capacity.
     *
     * @return over-capacity room count
     */
    public int getOverCapacityRooms() {
        return overCapacityRooms;
    }

    /**
     * Returns the count of courses exceeding their capacity.
     *
     * @return over-capacity course count
     */
    public int getOverCapacityCourses() {
        return overCapacityCourses;
    }

    /**
     * Returns the list of documented cascade rules.
     *
     * @return configured cascade rules
     */
    public List<CascadeRule> getConfiguredRules() {
        return configuredRules;
    }
}
