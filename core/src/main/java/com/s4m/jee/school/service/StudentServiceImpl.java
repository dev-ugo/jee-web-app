package com.s4m.jee.school.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.school.domain.Book;
import com.s4m.jee.school.domain.CascadeReport;
import com.s4m.jee.school.domain.Enrollment;
import com.s4m.jee.school.domain.Room;
import com.s4m.jee.school.domain.Student;
import com.s4m.jee.school.domain.StudentDetail;
import com.s4m.jee.school.persistence.BookRepository;
import com.s4m.jee.school.persistence.DataAccessException;
import com.s4m.jee.school.persistence.EnrollmentRepository;
import com.s4m.jee.school.persistence.RoomRepository;
import com.s4m.jee.school.persistence.StudentRepository;

/**
 * Default implementation of {@link StudentService} enforcing room capacity
 * and tracking cascade effects on update and deletion.
 */
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final RoomRepository roomRepository;
    private final BookRepository bookRepository;
    private final EnrollmentRepository enrollmentRepository;

    /**
     * Creates a student service backed by the supplied repositories.
     *
     * @param studentRepository the student repository
     * @param roomRepository the room repository
     * @param bookRepository the book repository
     * @param enrollmentRepository the enrollment repository
     */
    public StudentServiceImpl(StudentRepository studentRepository, RoomRepository roomRepository,
            BookRepository bookRepository, EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.roomRepository = roomRepository;
        this.bookRepository = bookRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    public List<Student> searchAndSort(String keyword, Integer roomFilter, String sortBy, String sortDir) {
        return studentRepository.searchAndSort(keyword, roomFilter, sortBy, sortDir);
    }

    @Override
    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    @Override
    public Optional<Student> findByNumber(String number) {
        if (number == null || number.isBlank()) {
            return Optional.empty();
        }
        return studentRepository.findById(number.trim());
    }

    @Override
    public Optional<StudentDetail> findDetail(String number) {
        Optional<Student> studentOpt = findByNumber(number);
        if (studentOpt.isEmpty()) {
            return Optional.empty();
        }
        Student student = studentOpt.get();
        Room room = student.getRoomNumber() > 0
                ? roomRepository.findById(student.getRoomNumber()).orElse(null)
                : null;
        List<Book> books = bookRepository.findByBorrower(student.getNumber());
        List<Enrollment> enrollments = enrollmentRepository.findByStudent(student.getNumber());
        return Optional.of(new StudentDetail(student, room, books, enrollments));
    }

    @Override
    public void createStudent(Student student) {
        validateStudent(student);
        if (studentRepository.findById(student.getNumber()).isPresent()) {
            throw new BusinessException("A student with number \"" + student.getNumber() + "\" already exists.");
        }
        if (student.getRoomNumber() > 0) {
            verifyRoomHasCapacity(student.getRoomNumber(), null);
        }
        try {
            studentRepository.create(student);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("A student with this number already exists.");
            }
            throw ex;
        }
        if (student.getRoomNumber() > 0) {
            syncPrimaryOccupant(student.getRoomNumber());
        }
    }

    @Override
    public CascadeReport updateStudent(String originalNumber, Student updated) {
        validateStudent(updated);
        Student existing = studentRepository.findById(originalNumber)
                .orElseThrow(() -> new BusinessException("Student not found: " + originalNumber));

        boolean renamed = !originalNumber.equals(updated.getNumber());
        if (renamed && studentRepository.findById(updated.getNumber()).isPresent()) {
            throw new BusinessException("The new student number \"" + updated.getNumber() + "\" is already in use.");
        }

        int oldRoom = existing.getRoomNumber();
        int newRoom = updated.getRoomNumber();
        if (newRoom > 0 && newRoom != oldRoom) {
            verifyRoomHasCapacity(newRoom, originalNumber);
        }

        int linkedBooks = bookRepository.findByBorrower(originalNumber).size();
        int linkedEnrollments = enrollmentRepository.countByStudent(originalNumber);

        try {
            studentRepository.update(originalNumber, updated);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("The student number \"" + updated.getNumber() + "\" already exists.");
            }
            throw ex;
        }

        if (oldRoom > 0 && oldRoom != newRoom) {
            syncPrimaryOccupant(oldRoom);
        }
        if (newRoom > 0) {
            syncPrimaryOccupant(newRoom);
        }

        String summary = renamed
                ? "Student renamed (" + originalNumber + " -> " + updated.getNumber()
                        + "): cascaded to " + linkedBooks + " book(s) and " + linkedEnrollments + " enrollment(s)."
                : "Student profile for " + updated.getName() + " (" + updated.getNumber() + ") updated.";
        return new CascadeReport("UPDATE", updated.getNumber(), 1,
                renamed ? linkedBooks : 0, renamed ? linkedEnrollments : 0, 0, summary);
    }

    @Override
    public CascadeReport deleteStudent(String number) {
        Student existing = studentRepository.findById(number)
                .orElseThrow(() -> new BusinessException("Student not found: " + number));

        int oldRoom = existing.getRoomNumber();
        int enrollmentsCount = enrollmentRepository.countByStudent(number);
        // Close active loan history entries cleanly before deleting the student.
        int releasedBooks = bookRepository.releaseAllByStudent(number, LocalDate.now());
        studentRepository.deleteById(number);

        if (oldRoom > 0) {
            syncPrimaryOccupant(oldRoom);
        }

        StringBuilder summary = new StringBuilder("Student " + existing.getName() + " (" + number + ") deleted");
        if (oldRoom > 0 || releasedBooks > 0 || enrollmentsCount > 0) {
            summary.append(" — cascade applied: ");
            if (oldRoom > 0) {
                summary.append("room ").append(oldRoom).append(" freed, ");
            }
            summary.append(releasedBooks).append(" book(s) returned, ");
            summary.append(enrollmentsCount).append(" enrollment(s) removed.");
        } else {
            summary.append(".");
        }
        return new CascadeReport("DELETE", number, 1, releasedBooks, enrollmentsCount, 0, summary.toString());
    }

    private void verifyRoomHasCapacity(int roomNumber, String ignoredStudentNumber) {
        Room room = roomRepository.findById(roomNumber)
                .orElseThrow(() -> new BusinessException("Room #" + roomNumber + " does not exist."));
        List<Student> occupants = studentRepository.findByRoomNumber(roomNumber);
        boolean alreadyAssigned = ignoredStudentNumber != null
                && occupants.stream().anyMatch(s -> ignoredStudentNumber.equals(s.getNumber()));
        if (!alreadyAssigned && occupants.size() >= room.getCapacity()) {
            throw new BusinessException("Room #" + roomNumber + " is full ("
                    + occupants.size() + "/" + room.getCapacity() + " occupants).");
        }
    }

    private void syncPrimaryOccupant(int roomNumber) {
        List<Student> occupants = studentRepository.findByRoomNumber(roomNumber);
        String primary = occupants.isEmpty() ? null : occupants.get(0).getNumber();
        roomRepository.syncPrimaryOccupant(roomNumber, primary);
    }

    private static void validateStudent(Student student) {
        if (student == null) {
            throw new BusinessException("Student data is missing.");
        }
        if (student.getNumber() == null || student.getNumber().isBlank() || student.getNumber().length() > 255) {
            throw new BusinessException("Student number is required (max 255 characters).");
        }
        if (student.getName() == null || student.getName().isBlank() || student.getName().length() > 255) {
            throw new BusinessException("Student full name is required (max 255 characters).");
        }
        if (student.getAge() < 5 || student.getAge() > 120) {
            throw new BusinessException("Student age must be between 5 and 120.");
        }
        if (student.getAddress() != null && student.getAddress().length() > 1000) {
            throw new BusinessException("Address must not exceed 1000 characters.");
        }
        student.setNumber(student.getNumber().trim());
        student.setName(student.getName().trim());
        student.setAddress(student.getAddress() != null ? student.getAddress().trim() : "");
    }
}
