package com.s4m.jee.studentmanagement.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.Chambre;
import com.s4m.jee.studentmanagement.domain.Student;
import com.s4m.jee.studentmanagement.persistence.ChambreRepository;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.persistence.StudentRepository;

/**
 * Implémentation métier de {@link ChambreService}.
 */
public class ChambreServiceImpl implements ChambreService {

    private final ChambreRepository chambreRepository;
    private final StudentRepository studentRepository;

    /**
     * Construit le service chambre avec ses dépôts.
     *
     * @param chambreRepository le dépôt des chambres
     * @param studentRepository le dépôt des élèves
     */
    public ChambreServiceImpl(ChambreRepository chambreRepository, StudentRepository studentRepository) {
        this.chambreRepository = chambreRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public List<Chambre> findAll() {
        return chambreRepository.findAll();
    }

    @Override
    public Optional<Chambre> findByNo(int no) {
        return chambreRepository.findById(no);
    }

    @Override
    public List<Student> findOccupants(int no) {
        return studentRepository.findByRoomNumber(no);
    }

    @Override
    public void createChambre(Chambre chambre) {
        validateChambre(chambre);
        if (chambreRepository.findById(chambre.getNo()).isPresent()) {
            throw new BusinessException("La chambre n° " + chambre.getNo() + " existe déjà.");
        }
        try {
            chambreRepository.create(chambre);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("La chambre n° " + chambre.getNo() + " existe déjà.");
            }
            throw ex;
        }
    }

    @Override
    public CascadeReport updateChambre(int originalNo, Chambre updated) {
        validateChambre(updated);
        Chambre existing = chambreRepository.findById(originalNo)
                .orElseThrow(() -> new BusinessException("Chambre introuvable : n° " + originalNo));

        if (originalNo != updated.getNo() && chambreRepository.findById(updated.getNo()).isPresent()) {
            throw new BusinessException("Le nouveau numéro de chambre " + updated.getNo() + " est déjà utilisé.");
        }
        int currentOccupants = studentRepository.countByRoomNumber(originalNo);
        if (updated.getCapacite() < currentOccupants) {
            throw new BusinessException("Impossible de réduire la capacité à " + updated.getCapacite()
                    + " : la chambre héberge actuellement " + currentOccupants + " élève(s).");
        }

        chambreRepository.update(originalNo, updated);

        boolean renamed = originalNo != updated.getNo();
        String summary = renamed
                ? "Chambre " + originalNo + " renommée en " + updated.getNo()
                        + " — mise à jour propagée en cascade à " + currentOccupants + " élève(s)."
                : "Chambre n° " + existing.getNo() + " mise à jour avec succès.";
        return new CascadeReport("UPDATE", "Chambre " + updated.getNo(),
                renamed ? currentOccupants : 0, 0, 0, 0, summary);
    }

    @Override
    public CascadeReport deleteChambre(int no) {
        chambreRepository.findById(no)
                .orElseThrow(() -> new BusinessException("Chambre introuvable : n° " + no));
        int occupants = studentRepository.countByRoomNumber(no);
        chambreRepository.deleteById(no);

        String summary = occupants > 0
                ? "Chambre n° " + no + " supprimée — cascade effectuée : " + occupants
                        + " élève(s) libéré(s) (chambre passée à NULL)."
                : "Chambre n° " + no + " supprimée.";
        return new CascadeReport("DELETE", "Chambre " + no, occupants, 0, 0, 0, summary);
    }

    @Override
    public void assignStudent(int roomNo, String studentNumber) {
        Chambre target = chambreRepository.findById(roomNo)
                .orElseThrow(() -> new BusinessException("Chambre introuvable : n° " + roomNo));
        Student student = studentRepository.findById(studentNumber)
                .orElseThrow(() -> new BusinessException("Élève introuvable : " + studentNumber));

        if (student.getRoomNumber() == roomNo) {
            throw new BusinessException("L'élève " + student.getName()
                    + " est déjà affecté à la chambre n° " + roomNo + " (double affectation interdite).");
        }
        int occupants = studentRepository.countByRoomNumber(roomNo);
        if (occupants >= target.getCapacite()) {
            throw new BusinessException("La chambre n° " + roomNo + " a atteint sa capacité maximale ("
                    + occupants + "/" + target.getCapacite() + ").");
        }

        int previousRoom = student.getRoomNumber();
        studentRepository.updateRoom(studentNumber, roomNo);

        if (previousRoom > 0) {
            syncPrimaryOccupant(previousRoom);
        }
        syncPrimaryOccupant(roomNo);
    }

    @Override
    public void releaseStudent(String studentNumber) {
        Student student = studentRepository.findById(studentNumber)
                .orElseThrow(() -> new BusinessException("Élève introuvable : " + studentNumber));
        int previousRoom = student.getRoomNumber();
        if (previousRoom <= 0) {
            throw new BusinessException("Cet élève n'est actuellement affecté à aucune chambre.");
        }
        studentRepository.updateRoom(studentNumber, null);
        syncPrimaryOccupant(previousRoom);
    }

    private void syncPrimaryOccupant(int roomNo) {
        List<Student> occupants = studentRepository.findByRoomNumber(roomNo);
        String primary = occupants.isEmpty() ? null : occupants.get(0).getNumber();
        chambreRepository.syncPrimaryOccupant(roomNo, primary);
    }

    private static void validateChambre(Chambre chambre) {
        if (chambre == null) {
            throw new BusinessException("Données de chambre manquantes.");
        }
        if (chambre.getNo() <= 0) {
            throw new BusinessException("Le numéro de chambre doit être un entier strictement positif.");
        }
        if (chambre.getPrix() == null || chambre.getPrix().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Le loyer mensuel doit être positif ou nul.");
        }
        if (chambre.getCapacite() < 1 || chambre.getCapacite() > 20) {
            throw new BusinessException("La capacité doit être comprise entre 1 et 20 places.");
        }
        if (chambre.getBatiment() != null && chambre.getBatiment().length() > 100) {
            throw new BusinessException("Le nom du bâtiment ne doit pas dépasser 100 caractères.");
        }
        chambre.setBatiment(chambre.getBatiment() != null ? chambre.getBatiment().trim() : "");
    }
}
