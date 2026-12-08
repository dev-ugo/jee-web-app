package com.s4m.jee.school.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a student's enrollment in a course, including optional grade and status.
 */
public class Enrollment {

    private String courseCode;
    private String studentNumber;
    private String studentName;
    private String courseTitle;
    private BigDecimal grade;
    private EnrollmentStatus status;
    private LocalDate enrolledAt;

    /**
     * Creates an empty enrollment with status {@link EnrollmentStatus#ENROLLED}.
     */
    public Enrollment() {
        this.status = EnrollmentStatus.ENROLLED;
        this.enrolledAt = LocalDate.now();
    }

    /**
     * Creates an enrollment with its persisted attributes.
     *
     * @param courseCode the course code
     * @param studentNumber the student number
     * @param grade the grade out of 20, or {@code null}
     * @param status the enrollment status
     * @param enrolledAt the enrollment date
     */
    public Enrollment(String courseCode, String studentNumber, BigDecimal grade,
            EnrollmentStatus status, LocalDate enrolledAt) {
        this.courseCode = courseCode;
        this.studentNumber = studentNumber;
        this.grade = grade;
        this.status = status != null ? status : EnrollmentStatus.ENROLLED;
        this.enrolledAt = enrolledAt != null ? enrolledAt : LocalDate.now();
    }

    /**
     * Returns the course code.
     *
     * @return the course code
     */
    public String getCourseCode() {
        return courseCode;
    }

    /**
     * Sets the course code.
     *
     * @param courseCode the course code
     */
    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    /**
     * Returns the enrolled student's number.
     *
     * @return the student number
     */
    public String getStudentNumber() {
        return studentNumber;
    }

    /**
     * Sets the enrolled student's number.
     *
     * @param studentNumber the student number
     */
    public void setStudentNumber(String studentNumber) {
        this.studentNumber = studentNumber;
    }

    /**
     * Returns the student's full name resolved by join.
     *
     * @return the student's name
     */
    public String getStudentName() {
        return studentName;
    }

    /**
     * Sets the student's full name.
     *
     * @param studentName the student's name
     */
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    /**
     * Returns the course title resolved by join.
     *
     * @return the course title
     */
    public String getCourseTitle() {
        return courseTitle;
    }

    /**
     * Sets the course title.
     *
     * @param courseTitle the course title
     */
    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    /**
     * Returns the grade out of 20, or {@code null} if not yet graded.
     *
     * @return the grade or {@code null}
     */
    public BigDecimal getGrade() {
        return grade;
    }

    /**
     * Sets the grade out of 20.
     *
     * @param grade the grade or {@code null}
     */
    public void setGrade(BigDecimal grade) {
        this.grade = grade;
    }

    /**
     * Returns the enrollment status.
     *
     * @return the status
     */
    public EnrollmentStatus getStatus() {
        return status;
    }

    /**
     * Sets the enrollment status.
     *
     * @param status the status
     */
    public void setStatus(EnrollmentStatus status) {
        this.status = status != null ? status : EnrollmentStatus.ENROLLED;
    }

    /**
     * Returns the enrollment date.
     *
     * @return the enrollment date
     */
    public LocalDate getEnrolledAt() {
        return enrolledAt;
    }

    /**
     * Sets the enrollment date.
     *
     * @param enrolledAt the enrollment date
     */
    public void setEnrolledAt(LocalDate enrolledAt) {
        this.enrolledAt = enrolledAt;
    }

    @Override
    public String toString() {
        return "Enrollment [courseCode=" + courseCode + ", studentNumber=" + studentNumber
                + ", grade=" + grade + ", status=" + status + "]";
    }
}
