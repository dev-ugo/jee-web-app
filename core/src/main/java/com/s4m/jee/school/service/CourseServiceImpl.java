package com.s4m.jee.school.service;

import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.domain.Course;
import com.s4m.jee.school.domain.Enrollment;
import com.s4m.jee.school.persistence.CourseRepository;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.persistence.EnrollmentRepository;

/**
 * Default implementation of {@link CourseService}.
 */
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    /**
     * Creates a course service backed by the supplied repositories.
     *
     * @param courseRepository the course repository
     * @param enrollmentRepository the enrollment repository
     */
    public CourseServiceImpl(CourseRepository courseRepository, EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    @Override
    public Optional<Course> findByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return courseRepository.findById(code.trim());
    }

    @Override
    public List<Enrollment> findEnrollments(String code) {
        return enrollmentRepository.findByCourse(code);
    }

    @Override
    public void createCourse(Course course) {
        validateCourse(course);
        if (courseRepository.findById(course.getCode()).isPresent()) {
            throw new BusinessException("A course with code \"" + course.getCode() + "\" already exists.");
        }
        try {
            courseRepository.create(course);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("A course with this code already exists.");
            }
            throw ex;
        }
    }

    @Override
    public CascadeReport updateCourse(String originalCode, Course updated) {
        validateCourse(updated);
        courseRepository.findById(originalCode)
                .orElseThrow(() -> new BusinessException("Course not found: " + originalCode));

        boolean renamed = !originalCode.equals(updated.getCode());
        if (renamed && courseRepository.findById(updated.getCode()).isPresent()) {
            throw new BusinessException("The new course code \"" + updated.getCode() + "\" is already in use.");
        }
        int activeEnrollments = courseRepository.countActiveEnrollments(originalCode);
        if (updated.getCapacity() < activeEnrollments) {
            throw new BusinessException("Cannot reduce capacity to " + updated.getCapacity()
                    + ": this course currently has " + activeEnrollments + " active enrollment(s).");
        }
        int totalEnrollments = courseRepository.countAllEnrollments(originalCode);
        courseRepository.update(originalCode, updated);

        String summary = renamed
                ? "Course " + originalCode + " renamed to " + updated.getCode()
                        + " — cascaded to " + totalEnrollments + " enrollment(s)."
                : "Course \"" + updated.getCode() + " - " + updated.getTitle() + "\" updated.";
        return new CascadeReport("UPDATE", updated.getCode(), 0, 0,
                renamed ? totalEnrollments : 0, 0, summary);
    }

    @Override
    public CascadeReport deleteCourse(String code) {
        Course existing = courseRepository.findById(code)
                .orElseThrow(() -> new BusinessException("Course not found: " + code));
        int totalEnrollments = courseRepository.countAllEnrollments(code);
        courseRepository.deleteById(code);

        String summary = "Course \"" + existing.getCode() + " - " + existing.getTitle() + "\" deleted"
                + (totalEnrollments > 0
                        ? " — cascade applied: " + totalEnrollments + " enrollment(s) removed."
                        : ".");
        return new CascadeReport("DELETE", code, 0, 0, totalEnrollments, 0, summary);
    }

    private static void validateCourse(Course course) {
        if (course == null) {
            throw new BusinessException("Course data is missing.");
        }
        if (course.getCode() == null || course.getCode().isBlank() || course.getCode().length() > 50) {
            throw new BusinessException("Course code is required (max 50 characters).");
        }
        if (course.getTitle() == null || course.getTitle().isBlank() || course.getTitle().length() > 255) {
            throw new BusinessException("Course title is required (max 255 characters).");
        }
        if (course.getHours() < 1 || course.getHours() > 500) {
            throw new BusinessException("Teaching hours must be between 1 and 500.");
        }
        if (course.getCredits() < 1 || course.getCredits() > 30) {
            throw new BusinessException("ECTS credits must be between 1 and 30.");
        }
        if (course.getCapacity() < 1 || course.getCapacity() > 500) {
            throw new BusinessException("Course capacity must be between 1 and 500 seats.");
        }
        if (course.getCoordinator() == null || course.getCoordinator().isBlank()
                || course.getCoordinator().length() > 255) {
            throw new BusinessException("Coordinator name is required (max 255 characters).");
        }
        course.setCode(course.getCode().trim().toUpperCase());
        course.setTitle(course.getTitle().trim());
        course.setCoordinator(course.getCoordinator().trim());
    }
}
