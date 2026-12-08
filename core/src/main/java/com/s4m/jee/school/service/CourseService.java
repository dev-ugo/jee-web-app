package com.s4m.jee.school.service;

import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.domain.Course;
import com.s4m.jee.school.domain.Enrollment;

/**
 * Business service contract for managing academic courses and cascade operations.
 */
public interface CourseService {

    /**
     * Returns all courses ordered by course code.
     *
     * @return all courses
     */
    List<Course> findAll();

    /**
     * Finds a course by code.
     *
     * @param code the course code
     * @return the matching course, if present
     */
    Optional<Course> findByCode(String code);

    /**
     * Returns all enrollments registered for a course.
     *
     * @param code the course code
     * @return course enrollments
     */
    List<Enrollment> findEnrollments(String code);

    /**
     * Validates and creates a new course.
     *
     * @param course the course to create
     */
    void createCourse(Course course);

    /**
     * Updates a course, checking active capacity and cascading course-code renames.
     *
     * @param originalCode the existing course code
     * @param updated the updated course values
     * @return a cascade impact report
     */
    CascadeReport updateCourse(String originalCode, Course updated);

    /**
     * Deletes a course and cascades deletion of its enrollments.
     *
     * @param code the course code to delete
     * @return a cascade impact report
     */
    CascadeReport deleteCourse(String code);
}
