package com.s4m.jee.studentmanagement.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.Chambre;
import com.s4m.jee.studentmanagement.domain.Inscrit;
import com.s4m.jee.studentmanagement.domain.Livre;
import com.s4m.jee.studentmanagement.domain.Student;
import com.s4m.jee.studentmanagement.domain.StudentDetail;
import com.s4m.jee.studentmanagement.persistence.ChambreRepository;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.persistence.InscritRepository;
import com.s4m.jee.studentmanagement.persistence.LivreRepository;
import com.s4m.jee.studentmanagement.persistence.StudentRepository;

/**
 * Implémentation métier de {@link StudentService} garantissant la cohérence des affectations
 * de chambres et la traçabilité des opérations en cascade.
 */
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final ChambreRepository chambreRepository;
    private final LivreRepository livreRepository;
    private final InscritRepository inscritRepository;

    /**
     * Construit le service élève avec ses dépôts d'accès aux données.
     *
     * @param studentRepository le dépôt des élèves
     * @param chambreRepository le dépôt des chambres
     * @param livreRepository le dépôt des livres
     * @param inscritRepository le dépôt des inscriptions
     */
    public StudentServiceImpl(StudentRepository studentRepository, ChambreRepository chambreRepository,
            LivreRepository livreRepository, InscritRepository inscritRepository) {
        this.studentRepository = studentRepository;
        this.chambreRepository = chambreRepository;
        this.livreRepository = livreRepository;
        this.inscritRepository = inscritRepository;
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
        Chambre chambre = student.getRoomNumber() > 0
                ? chambreRepository.findById(student.getRoomNumber()).orElse(null)
                : null;
        List<Livre> books = livreRepository.findByBorrower(student.getNumber());
        List<Inscrit> enrollments = inscritRepository.findByStudent(student.getNumber());
        return Optional.of(new StudentDetail(student, chambre, books, enrollments));
    }

    @Override
    public void createStudent(Student student) {
        validateStudent(student);
        if (studentRepository.findById(student.getNumber()).isPresent()) {
            throw new BusinessException("Un élève avec le numéro « " + student.getNumber() + " » existe déjà.");
        }
        if (student.getRoomNumber() > 0) {
            verifyRoomHasCapacity(student.getRoomNumber(), null);
        }
        try {
            studentRepository.create(student);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("Un élève avec ce numéro existe déjà.");
            }
            throw ex;
        }
        if (student.getRoomNumber() > 0) {
            syncRoomPrimaryOccupant(student.getRoomNumber());
        }
    }

    @Override
    public CascadeReport updateStudent(String originalNumber, Student updated) {
        validateStudent(updated);
        Student existing = studentRepository.findById(originalNumber)
                .orElseThrow(() -> new BusinessException("Élève introuvable : " + originalNumber));

        boolean renamed = !originalNumber.equals(updated.getNumber());
        if (renamed && studentRepository.findById(updated.getNumber()).isPresent()) {
            throw new BusinessException("Le nouveau numéro « " + updated.getNumber() + " » est déjà utilisé.");
        }

        int oldRoom = existing.getRoomNumber();
        int newRoom = updated.getRoomNumber();
        if (newRoom > 0 && newRoom != oldRoom) {
            verifyRoomHasCapacity(newRoom, originalNumber);
        }

        int linkedBooks = livreRepository.findByBorrower(originalNumber).size();
        int linkedEnrollments = inscritRepository.countByStudent(originalNumber);

        try {
            studentRepository.update(originalNumber, updated);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("Le numéro « " + updated.getNumber() + " » existe déjà.");
            }
            throw ex;
        }

        if (oldRoom > 0 && oldRoom != newRoom) {
            syncRoomPrimaryOccupant(oldRoom);
        }
        if (newRoom > 0) {
            syncRoomPrimaryOccupant(newRoom);
        }

        String summary;
        if (renamed) {
            summary = "Élève renommé (" + originalNumber + " → " + updated.getNumber() + ") : "
                    + "mise à jour propagée en cascade à " + linkedBooks + " livre(s) et "
                    + linkedEnrollments + " inscription(s).";
        } else {
            summary = "Fiche de l'élève " + updated.getName() + " (" + updated.getNumber() + ") mise à jour.";
        }
        return new CascadeReport("UPDATE", updated.getNumber(), 1,
                renamed ? linkedBooks : 0, renamed ? linkedEnrollments : 0, 0, summary);
    }

    @Override
    public CascadeReport deleteStudent(String number) {
        Student existing = studentRepository.findById(number)
                .orElseThrow(() -> new BusinessException("Élève introuvable : " + number));

        int oldRoom = existing.getRoomNumber();
        int enrollmentsCount = inscritRepository.countByStudent(number);
        // Clôture proprement les prêts actifs dans l'historique avant la suppression (cascade ON DELETE SET NULL / CASCADE)
        int releasedBooks = livreRepository.releaseAllByStudent(number, LocalDate.now());
        studentRepository.deleteById(number);

        if (oldRoom > 0) {
            syncRoomPrimaryOccupant(oldRoom);
        }

        StringBuilder summary = new StringBuilder("Élève " + existing.getName() + " (" + number + ") supprimé");
        if (oldRoom > 0 || releasedBooks > 0 || enrollmentsCount > 0) {
            summary.append(" — cascade effectuée : ");
            summary.append(oldRoom > 0 ? "chambre " + oldRoom + " libérée, " : "");
            summary.append(releasedBooks).append(" livre(s) restitué(s), ");
            summary.append(enrollmentsCount).append(" inscription(s) supprimée(s).");
        } else {
            summary.append(".");
        }
        return new CascadeReport("DELETE", number, 1, releasedBooks, enrollmentsCount, 0, summary.toString());
    }

    private void verifyRoomHasCapacity(int roomNo, String ignoredStudentNumber) {
        Chambre chambre = chambreRepository.findById(roomNo)
                .orElseThrow(() -> new BusinessException("La chambre n° " + roomNo + " n'existe pas."));
        List<Student> occupants = studentRepository.findByRoomNumber(roomNo);
        boolean alreadyInRoom = ignoredStudentNumber != null
                && occupants.stream().anyMatch(s -> ignoredStudentNumber.equals(s.getNumber()));
        if (!alreadyInRoom && occupants.size() >= chambre.getCapacite()) {
            throw new BusinessException("La chambre n° " + roomNo + " est complète ("
                    + occupants.size() + "/" + chambre.getCapacite() + " occupants).");
        }
    }

    private void syncRoomPrimaryOccupant(int roomNo) {
        List<Student> occupants = studentRepository.findByRoomNumber(roomNo);
        String primary = occupants.isEmpty() ? null : occupants.get(0).getNumber();
        chambreRepository.syncPrimaryOccupant(roomNo, primary);
    }

    private static void validateStudent(Student student) {
        if (student == null) {
            throw new BusinessException("Données élève manquantes.");
        }
        if (student.getNumber() == null || student.getNumber().isBlank() || student.getNumber().length() > 255) {
            throw new BusinessException("Le numéro d'élève est obligatoire (255 caractères maximum).");
        }
        if (student.getName() == null || student.getName().isBlank() || student.getName().length() > 255) {
            throw new BusinessException("Le nom de l'élève est obligatoire (255 caractères maximum).");
        }
        if (student.getAge() < 5 || student.getAge() > 120) {
            throw new BusinessException("L'âge de l'élève doit être compris entre 5 et 120 ans.");
        }
        if (student.getAddress() != null && student.getAddress().length() > 1000) {
            throw new BusinessException("L'adresse ne doit pas dépasser 1000 caractères.");
        }
        student.setNumber(student.getNumber().trim());
        student.setName(student.getName().trim());
        student.setAddress(student.getAddress() != null ? student.getAddress().trim() : "");
    }
}
