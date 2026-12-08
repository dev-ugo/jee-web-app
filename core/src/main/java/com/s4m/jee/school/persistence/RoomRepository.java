package com.s4m.jee.school.persistence;

import com.s4m.jee.school.domain.Room;

/**
 * Data access contract for {@link Room} records.
 */
public interface RoomRepository extends GenericDao<Room, Integer> {

    /**
     * Updates a room, including primary-key renames cascaded to {@code students.room_number}.
     *
     * @param originalRoomNumber the current room number
     * @param updated the new room attributes
     * @return {@code true} if the room was updated
     */
    boolean update(int originalRoomNumber, Room updated);

    /**
     * Synchronizes the {@code rooms.primary_student_number} reference column with the current occupants.
     *
     * @param roomNumber the room number
     * @param primaryStudentNumber the primary occupant's student number, or {@code null}
     */
    void syncPrimaryOccupant(int roomNumber, String primaryStudentNumber);
}
