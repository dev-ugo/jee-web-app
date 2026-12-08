package com.s4m.jee.school.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;

/**
 * Aggregates a student's complete profile: personal details, assigned room,
 * currently borrowed books, course enrollments, and computed grade average.
 */
public class StudentDetail {

    private final Student student;
    private final Room room;
    private final List<Book> borrowedBooks;
    private final List<Enrollment> enrollments;
    private final BigDecimal averageGrade;

    /**
     * Builds a student detail view and computes the average across active graded enrollments.
     *
     * @param student the student entity
     * @param room the assigned room, or {@code null}
     * @param borrowedBooks books currently borrowed by this student
     * @param enrollments course enrollments for this student
     */
    public StudentDetail(Student student, Room room, List<Book> borrowedBooks, List<Enrollment> enrollments) {
        this.student = student;
        this.room = room;
        this.borrowedBooks = borrowedBooks != null ? borrowedBooks : Collections.emptyList();
        this.enrollments = enrollments != null ? enrollments : Collections.emptyList();
        this.averageGrade = computeAverage(this.enrollments);
    }

    private static BigDecimal computeAverage(List<Enrollment> items) {
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        for (Enrollment item : items) {
            if (item.getGrade() != null && item.getStatus() != EnrollmentStatus.CANCELLED) {
                sum = sum.add(item.getGrade());
                count++;
            }
        }
        if (count == 0) {
            return null;
        }
        return sum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    /**
     * Returns the student entity.
     *
     * @return the student
     */
    public Student getStudent() {
        return student;
    }

    /**
     * Returns the assigned room, or {@code null}.
     *
     * @return the room or {@code null}
     */
    public Room getRoom() {
        return room;
    }

    /**
     * Returns the books currently borrowed by this student.
     *
     * @return the borrowed books list
     */
    public List<Book> getBorrowedBooks() {
        return borrowedBooks;
    }

    /**
     * Returns the student's course enrollments.
     *
     * @return the enrollments list
     */
    public List<Enrollment> getEnrollments() {
        return enrollments;
    }

    /**
     * Returns the average grade out of 20 across non-cancelled graded courses.
     *
     * @return the average grade, or {@code null} if no grades exist
     */
    public BigDecimal getAverageGrade() {
        return averageGrade;
    }
}
