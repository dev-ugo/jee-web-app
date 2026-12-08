package com.s4m.jee.school.persistence;

import com.s4m.jee.school.domain.Course;

/**
 * Data access contract for {@link Course} records.
 */
public interface CourseRepository extends GenericDao<Course, String> {

    /**
     * Updates a course, including code renames cascaded to {@code enrollments.course_code}.
     *
     * @param originalCode the current course code
     * @param updated the updated course values
     * @return {@code true} if updated
     */
    boolean update(String originalCode, Course updated);

    /**
     * Counts active (non-cancelled) enrollments for a course.
     *
     * @param code the course code
     * @return active enrollment count
     */
    int countActiveEnrollments(String code);

    /**
     * Counts all enrollments (including cancelled) for a course.
     *
     * @param code the course code
     * @return total enrollment count
     */
    int countAllEnrollments(String code);
}
