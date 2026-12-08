package com.s4m.jee.school.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Enrollment;
import com.s4m.jee.school.domain.EnrollmentStatus;

/**
 * Business service contract for managing student course enrollments, grades, and statuses.
 */
public interface EnrollmentService {

    /**
     * Finds enrollments matching optional course, student, and status filters.
     *
     * @param courseCode optional course code
     * @param studentNumber optional student number
     * @param status optional enrollment status
     * @return matching enrollments
     */
    List<Enrollment> findFiltered(String courseCode, String studentNumber, EnrollmentStatus status);

    /**
     * Finds an enrollment by composite key.
     *
     * @param courseCode the course code
     * @param studentNumber the student number
     * @return the matching enrollment, if present
     */
    Optional<Enrollment> findByKey(String courseCode, String studentNumber);

    /**
     * Enrolls a student in a course while preventing duplicates and enforcing course capacity.
     *
     * @param courseCode the course code
     * @param studentNumber the student number
     * @param grade optional grade out of 20
     * @param status optional explicit status (auto-derived from grade when {@code null})
     */
    void enrollStudent(String courseCode, String studentNumber, BigDecimal grade, EnrollmentStatus status);

    /**
     * Updates the grade and status of an existing enrollment.
     *
     * @param courseCode the course code
     * @param studentNumber the student number
     * @param grade optional grade out of 20
     * @param status optional explicit status (auto-derived from grade when {@code null})
     */
    void updateEnrollment(String courseCode, String studentNumber, BigDecimal grade, EnrollmentStatus status);

    /**
     * Deletes an enrollment.
     *
     * @param courseCode the course code
     * @param studentNumber the student number
     */
    void deleteEnrollment(String courseCode, String studentNumber);
}
