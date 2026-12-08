package com.s4m.jee.school.service;

import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.domain.Student;
import com.s4m.jee.school.domain.StudentDetail;

/**
 * Business service contract for managing students, their room assignments, and cascade operations.
 */
public interface StudentService {

    /**
     * Searches and sorts students by optional keyword and room filter.
     *
     * @param keyword optional text matched against number, name, or address
     * @param roomFilter optional room number ({@code -1} for unassigned, {@code null} for all)
     * @param sortBy sort column ({@code number}, {@code name}, {@code age}, {@code room})
     * @param sortDir sort direction ({@code asc} or {@code desc})
     * @return matching students
     */
    List<Student> searchAndSort(String keyword, Integer roomFilter, String sortBy, String sortDir);

    /**
     * Returns all students ordered by student number.
     *
     * @return all students
     */
    List<Student> findAll();

    /**
     * Finds a student by student number.
     *
     * @param number the student number
     * @return the matching student, if present
     */
    Optional<Student> findByNumber(String number);

    /**
     * Loads a student's complete profile including room, borrowed books, enrollments, and average grade.
     *
     * @param number the student number
     * @return the student detail view, if present
     */
    Optional<StudentDetail> findDetail(String number);

    /**
     * Validates and creates a new student.
     *
     * @param student the student to create
     */
    void createStudent(Student student);

    /**
     * Updates a student, propagating primary-key renames in cascade.
     *
     * @param originalNumber the existing student number
     * @param updated the updated student data
     * @return a cascade impact report
     */
    CascadeReport updateStudent(String originalNumber, Student updated);

    /**
     * Deletes a student, releasing books, detaching room occupancy, and cascading enrollment removal.
     *
     * @param number the student number to delete
     * @return a cascade impact report
     */
    CascadeReport deleteStudent(String number);
}
