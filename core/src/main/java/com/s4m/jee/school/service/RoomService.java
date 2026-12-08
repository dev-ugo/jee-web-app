package com.s4m.jee.school.service;

import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.domain.Room;
import com.s4m.jee.school.domain.Student;

/**
 * Business service contract for managing residence rooms, capacity checks, and occupant assignments.
 */
public interface RoomService {

    /**
     * Returns all rooms ordered by room number.
     *
     * @return all rooms
     */
    List<Room> findAll();

    /**
     * Finds a room by room number.
     *
     * @param roomNumber the room number
     * @return the matching room, if present
     */
    Optional<Room> findByNumber(int roomNumber);

    /**
     * Returns all students currently assigned to a room.
     *
     * @param roomNumber the room number
     * @return the room's occupants
     */
    List<Student> findOccupants(int roomNumber);

    /**
     * Validates and creates a new room.
     *
     * @param room the room to create
     */
    void createRoom(Room room);

    /**
     * Updates a room, validating capacity against current occupants and cascading room-number renames.
     *
     * @param originalRoomNumber the existing room number
     * @param updated the updated room data
     * @return a cascade impact report
     */
    CascadeReport updateRoom(int originalRoomNumber, Room updated);

    /**
     * Deletes a room and detaches any assigned occupants ({@code ON DELETE SET NULL}).
     *
     * @param roomNumber the room number to delete
     * @return a cascade impact report
     */
    CascadeReport deleteRoom(int roomNumber);

    /**
     * Assigns or transfers a student to a room while enforcing capacity and preventing double assignment.
     *
     * @param roomNumber the target room number
     * @param studentNumber the student number
     */
    void assignStudent(int roomNumber, String studentNumber);

    /**
     * Removes a student from their current room.
     *
     * @param studentNumber the student number
     */
    void releaseStudent(String studentNumber);
}
