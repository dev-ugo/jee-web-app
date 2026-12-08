package com.s4m.jee.school.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Course;
import com.s4m.jee.school.domain.Enrollment;
import com.s4m.jee.school.domain.EnrollmentStatus;
import com.s4m.jee.school.persistence.CourseRepository;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.persistence.EnrollmentRepository;
import com.s4m.jee.school.persistence.StudentRepository;

/**
 * Default implementation of {@link EnrollmentService}.
 */
public class EnrollmentServiceImpl implements EnrollmentService {

    private static final BigDecimal MIN_GRADE = BigDecimal.ZERO;
    private static final BigDecimal MAX_GRADE = new BigDecimal("20");
    private static final BigDecimal PASS_GRADE = new BigDecimal("10");

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    /**
     * Creates an enrollment service backed by the supplied repositories.
     *
     * @param enrollmentRepository the enrollment repository
     * @param studentRepository the student repository
     * @param courseRepository the course repository
     */
    public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository,
            StudentRepository studentRepository, CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    public List<Enrollment> findFiltered(String courseCode, String studentNumber, EnrollmentStatus status) {
        return enrollmentRepository.findFiltered(courseCode, studentNumber, status);
    }

    @Override
    public Optional<Enrollment> findByKey(String courseCode, String studentNumber) {
        if (courseCode == null || studentNumber == null) {
            return Optional.empty();
        }
        return enrollmentRepository.findByKey(courseCode.trim(), studentNumber.trim());
    }

    @Override
    public void enrollStudent(String courseCode, String studentNumber, BigDecimal grade, EnrollmentStatus status) {
        if (courseCode == null || courseCode.isBlank() || studentNumber == null || studentNumber.isBlank()) {
            throw new BusinessException("Both student and course must be selected.");
        }
        String cleanCode = courseCode.trim();
        String cleanNumber = studentNumber.trim();

        Course course = courseRepository.findById(cleanCode)
                .orElseThrow(() -> new BusinessException("Course not found: " + cleanCode));
        studentRepository.findById(cleanNumber)
                .orElseThrow(() -> new BusinessException("Student not found: " + cleanNumber));

        if (enrollmentRepository.findByKey(cleanCode, cleanNumber).isPresent()) {
            throw new BusinessException("This student is already enrolled in course \""
                    + cleanCode + "\" (duplicates are not allowed).");
        }
        if (course.isFull()) {
            throw new BusinessException("Course \"" + cleanCode + "\" is full ("
                    + course.getEnrolledCount() + "/" + course.getCapacity() + " seats).");
        }

        validateGrade(grade);
        EnrollmentStatus resolvedStatus = resolveStatus(grade, status);
        Enrollment enrollment = new Enrollment(cleanCode, cleanNumber, grade, resolvedStatus, LocalDate.now());
        try {
            enrollmentRepository.create(enrollment);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("This student is already enrolled in this course.");
            }
            throw ex;
        }
    }

    @Override
    public void updateEnrollment(String courseCode, String studentNumber, BigDecimal grade, EnrollmentStatus status) {
        Enrollment existing = enrollmentRepository.findByKey(courseCode, studentNumber)
                .orElseThrow(() -> new BusinessException("Enrollment not found."));
        validateGrade(grade);
        EnrollmentStatus resolvedStatus = resolveStatus(grade, status);

        if (existing.getStatus() == EnrollmentStatus.CANCELLED && resolvedStatus != EnrollmentStatus.CANCELLED) {
            Course course = courseRepository.findById(courseCode)
                    .orElseThrow(() -> new BusinessException("Course not found: " + courseCode));
            if (course.isFull()) {
                throw new BusinessException("Cannot reactivate enrollment: course \""
                        + courseCode + "\" is full.");
            }
        }
        enrollmentRepository.updateGradeAndStatus(courseCode, studentNumber, grade, resolvedStatus);
    }

    @Override
    public void deleteEnrollment(String courseCode, String studentNumber) {
        if (!enrollmentRepository.delete(courseCode, studentNumber)) {
            throw new BusinessException("Enrollment not found or already deleted.");
        }
    }

    private static void validateGrade(BigDecimal grade) {
        if (grade != null && (grade.compareTo(MIN_GRADE) < 0 || grade.compareTo(MAX_GRADE) > 0)) {
            throw new BusinessException("Grade must be between 0 and 20.");
        }
    }

    private static EnrollmentStatus resolveStatus(BigDecimal grade, EnrollmentStatus requested) {
        if (requested != null) {
            return requested;
        }
        if (grade == null) {
            return EnrollmentStatus.ENROLLED;
        }
        return grade.compareTo(PASS_GRADE) >= 0 ? EnrollmentStatus.PASSED : EnrollmentStatus.FAILED;
    }
}
