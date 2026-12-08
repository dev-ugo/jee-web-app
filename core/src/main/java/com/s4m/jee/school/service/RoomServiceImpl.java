package com.s4m.jee.school.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.domain.Room;
import com.s4m.jee.school.domain.Student;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.persistence.RoomRepository;
import com.s4m.jee.school.persistence.StudentRepository;

/**
 * Default implementation of {@link RoomService}.
 */
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final StudentRepository studentRepository;

    /**
     * Creates a room service backed by the supplied repositories.
     *
     * @param roomRepository the room repository
     * @param studentRepository the student repository
     */
    public RoomServiceImpl(RoomRepository roomRepository, StudentRepository studentRepository) {
        this.roomRepository = roomRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public List<Room> findAll() {
        return roomRepository.findAll();
    }

    @Override
    public Optional<Room> findByNumber(int roomNumber) {
        return roomRepository.findById(roomNumber);
    }

    @Override
    public List<Student> findOccupants(int roomNumber) {
        return studentRepository.findByRoomNumber(roomNumber);
    }

    @Override
    public void createRoom(Room room) {
        validateRoom(room);
        if (roomRepository.findById(room.getRoomNumber()).isPresent()) {
            throw new BusinessException("Room #" + room.getRoomNumber() + " already exists.");
        }
        try {
            roomRepository.create(room);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("Room #" + room.getRoomNumber() + " already exists.");
            }
            throw ex;
        }
    }

    @Override
    public CascadeReport updateRoom(int originalRoomNumber, Room updated) {
        validateRoom(updated);
        Room existing = roomRepository.findById(originalRoomNumber)
                .orElseThrow(() -> new BusinessException("Room not found: #" + originalRoomNumber));

        if (originalRoomNumber != updated.getRoomNumber()
                && roomRepository.findById(updated.getRoomNumber()).isPresent()) {
            throw new BusinessException("Room #" + updated.getRoomNumber() + " is already in use.");
        }
        int currentOccupants = studentRepository.countByRoomNumber(originalRoomNumber);
        if (updated.getCapacity() < currentOccupants) {
            throw new BusinessException("Cannot reduce capacity to " + updated.getCapacity()
                    + ": room currently hosts " + currentOccupants + " student(s).");
        }

        roomRepository.update(originalRoomNumber, updated);

        boolean renamed = originalRoomNumber != updated.getRoomNumber();
        String summary = renamed
                ? "Room #" + originalRoomNumber + " renamed to #" + updated.getRoomNumber()
                        + " — cascaded to " + currentOccupants + " student(s)."
                : "Room #" + existing.getRoomNumber() + " updated successfully.";
        return new CascadeReport("UPDATE", "Room " + updated.getRoomNumber(),
                renamed ? currentOccupants : 0, 0, 0, 0, summary);
    }

    @Override
    public CascadeReport deleteRoom(int roomNumber) {
        roomRepository.findById(roomNumber)
                .orElseThrow(() -> new BusinessException("Room not found: #" + roomNumber));
        int occupants = studentRepository.countByRoomNumber(roomNumber);
        roomRepository.deleteById(roomNumber);

        String summary = occupants > 0
                ? "Room #" + roomNumber + " deleted — cascade applied: " + occupants
                        + " student(s) unassigned (room set to NULL)."
                : "Room #" + roomNumber + " deleted.";
        return new CascadeReport("DELETE", "Room " + roomNumber, occupants, 0, 0, 0, summary);
    }

    @Override
    public void assignStudent(int roomNumber, String studentNumber) {
        Room target = roomRepository.findById(roomNumber)
                .orElseThrow(() -> new BusinessException("Room not found: #" + roomNumber));
        Student student = studentRepository.findById(studentNumber)
                .orElseThrow(() -> new BusinessException("Student not found: " + studentNumber));

        if (student.getRoomNumber() == roomNumber) {
            throw new BusinessException("Student " + student.getName()
                    + " is already assigned to Room #" + roomNumber + " (duplicate assignment rejected).");
        }
        int occupants = studentRepository.countByRoomNumber(roomNumber);
        if (occupants >= target.getCapacity()) {
            throw new BusinessException("Room #" + roomNumber + " has reached maximum capacity ("
                    + occupants + "/" + target.getCapacity() + ").");
        }

        int previousRoom = student.getRoomNumber();
        studentRepository.updateRoom(studentNumber, roomNumber);

        if (previousRoom > 0) {
            syncPrimaryOccupant(previousRoom);
        }
        syncPrimaryOccupant(roomNumber);
    }

    @Override
    public void releaseStudent(String studentNumber) {
        Student student = studentRepository.findById(studentNumber)
                .orElseThrow(() -> new BusinessException("Student not found: " + studentNumber));
        int previousRoom = student.getRoomNumber();
        if (previousRoom <= 0) {
            throw new BusinessException("This student is not currently assigned to any room.");
        }
        studentRepository.updateRoom(studentNumber, null);
        syncPrimaryOccupant(previousRoom);
    }

    private void syncPrimaryOccupant(int roomNumber) {
        List<Student> occupants = studentRepository.findByRoomNumber(roomNumber);
        String primary = occupants.isEmpty() ? null : occupants.get(0).getNumber();
        roomRepository.syncPrimaryOccupant(roomNumber, primary);
    }

    private static void validateRoom(Room room) {
        if (room == null) {
            throw new BusinessException("Room data is missing.");
        }
        if (room.getRoomNumber() <= 0) {
            throw new BusinessException("Room number must be a positive integer.");
        }
        if (room.getMonthlyRent() == null || room.getMonthlyRent().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Monthly rent must be zero or positive.");
        }
        if (room.getCapacity() < 1 || room.getCapacity() > 20) {
            throw new BusinessException("Room capacity must be between 1 and 20.");
        }
        if (room.getBuilding() != null && room.getBuilding().length() > 100) {
            throw new BusinessException("Building name must not exceed 100 characters.");
        }
        room.setBuilding(room.getBuilding() != null ? room.getBuilding().trim() : "");
    }
}
