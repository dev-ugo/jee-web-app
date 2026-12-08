package com.s4m.jee.school.persistence;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Enrollment;
import com.s4m.jee.school.domain.EnrollmentStatus;

/**
 * Data access contract for {@link Enrollment} records.
 */
public interface EnrollmentRepository {

    /**
     * Finds an enrollment by its composite key {@code (courseCode, studentNumber)}.
     *
     * @param courseCode the course code
     * @param studentNumber the student number
     * @return the matching enrollment, if present
     */
    Optional<Enrollment> findByKey(String courseCode, String studentNumber);

    /**
     * Finds enrollments matching optional course, student, and status filters.
     *
     * @param courseCode optional course code filter
     * @param studentNumber optional student number filter
     * @param status optional status filter
     * @return matching enrollments
     */
    List<Enrollment> findFiltered(String courseCode, String studentNumber, EnrollmentStatus status);

    /**
     * Returns all enrollments for a student.
     *
     * @param studentNumber the student number
     * @return the student's enrollments
     */
    List<Enrollment> findByStudent(String studentNumber);

    /**
     * Returns all enrollments for a course.
     *
     * @param courseCode the course code
     * @return the course's enrollments
     */
    List<Enrollment> findByCourse(String courseCode);

    /**
     * Inserts a new enrollment.
     *
     * @param enrollment the enrollment to create
     * @return {@code true} if inserted
     */
    boolean create(Enrollment enrollment);

    /**
     * Updates the grade and status of an existing enrollment.
     *
     * @param courseCode the course code
     * @param studentNumber the student number
     * @param grade the new grade out of 20, or {@code null}
     * @param status the new status
     * @return {@code true} if updated
     */
    boolean updateGradeAndStatus(String courseCode, String studentNumber, BigDecimal grade, EnrollmentStatus status);

    /**
     * Deletes an enrollment by its composite key.
     *
     * @param courseCode the course code
     * @param studentNumber the student number
     * @return {@code true} if deleted
     */
    boolean delete(String courseCode, String studentNumber);

    /**
     * Counts enrollments linked to a student.
     *
     * @param studentNumber the student number
     * @return enrollment count
     */
    int countByStudent(String studentNumber);
}
