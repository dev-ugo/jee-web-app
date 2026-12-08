package com.s4m.jee.school.persistence;

import java.util.List;
import com.s4m.jee.school.domain.Student;

/**
 * Data access contract for {@link Student} records, including search, sorting,
 * room assignment updates, and primary-key cascade renames.
 */
public interface StudentRepository extends GenericDao<Student, String> {

    /**
     * Searches and sorts students by optional keyword and room filter.
     *
     * @param keyword optional text matched against number, name, or address
     * @param roomFilter optional room number ({@code -1} for unassigned students, {@code null} for all)
     * @param sortBy sort column ({@code number}, {@code name}, {@code age}, {@code room})
     * @param sortDir sort direction ({@code asc} or {@code desc})
     * @return the matching students
     */
    List<Student> searchAndSort(String keyword, Integer roomFilter, String sortBy, String sortDir);

    /**
     * Returns all students currently assigned to the given room.
     *
     * @param roomNumber the room number
     * @return the list of room occupants
     */
    List<Student> findByRoomNumber(int roomNumber);

    /**
     * Returns all students without an assigned room.
     *
     * @return unassigned students
     */
    List<Student> findUnassigned();

    /**
     * Updates a student record, supporting primary key renames propagated via SQL cascades.
     *
     * @param originalNumber the existing student number
     * @param updated the updated student values
     * @return {@code true} if the student was updated
     */
    boolean update(String originalNumber, Student updated);

    /**
     * Assigns or clears a student's room.
     *
     * @param studentNumber the student number
     * @param roomNumber the target room number, or {@code null} to unassign
     * @return {@code true} if updated
     */
    boolean updateRoom(String studentNumber, Integer roomNumber);

    /**
     * Counts the number of students currently assigned to a room.
     *
     * @param roomNumber the room number
     * @return the occupant count
     */
    int countByRoomNumber(int roomNumber);
}
