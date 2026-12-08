package com.s4m.jee.studentmanagement.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import com.s4m.jee.studentmanagement.domain.Inscrit;
import com.s4m.jee.studentmanagement.domain.UV;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.persistence.InscritRepository;
import com.s4m.jee.studentmanagement.persistence.StudentRepository;
import com.s4m.jee.studentmanagement.persistence.UvRepository;

/**
 * Implémentation métier de {@link InscritService}.
 */
public class InscritServiceImpl implements InscritService {

    private static final BigDecimal MIN_NOTE = BigDecimal.ZERO;
    private static final BigDecimal MAX_NOTE = new BigDecimal("20");
    private static final BigDecimal PASS_NOTE = new BigDecimal("10");
    private static final Set<String> VALID_STATUSES = Set.of(
            Inscrit.STATUS_INSCRIT,
            Inscrit.STATUS_VALIDE,
            Inscrit.STATUS_AJOURNE,
            Inscrit.STATUS_ANNULE);

    private final InscritRepository inscritRepository;
    private final StudentRepository studentRepository;
    private final UvRepository uvRepository;

    /**
     * Construit le service d'inscriptions avec ses dépôts.
     *
     * @param inscritRepository le dépôt des inscriptions
     * @param studentRepository le dépôt des élèves
     * @param uvRepository le dépôt des UV
     */
    public InscritServiceImpl(InscritRepository inscritRepository, StudentRepository studentRepository,
            UvRepository uvRepository) {
        this.inscritRepository = inscritRepository;
        this.studentRepository = studentRepository;
        this.uvRepository = uvRepository;
    }

    @Override
    public List<Inscrit> findFiltered(String uvCode, String studentNumber, String statut) {
        return inscritRepository.findFiltered(uvCode, studentNumber, statut);
    }

    @Override
    public Optional<Inscrit> findByKey(String uvCode, String studentNumber) {
        if (uvCode == null || studentNumber == null) {
            return Optional.empty();
        }
        return inscritRepository.findByKey(uvCode.trim(), studentNumber.trim());
    }

    @Override
    public void enrollStudent(String uvCode, String studentNumber, BigDecimal note, String statut) {
        if (uvCode == null || uvCode.isBlank() || studentNumber == null || studentNumber.isBlank()) {
            throw new BusinessException("L'élève et l'UV doivent être sélectionnés.");
        }
        String cleanCode = uvCode.trim();
        String cleanNum = studentNumber.trim();

        UV uv = uvRepository.findById(cleanCode)
                .orElseThrow(() -> new BusinessException("UV introuvable : " + cleanCode));
        studentRepository.findById(cleanNum)
                .orElseThrow(() -> new BusinessException("Élève introuvable : " + cleanNum));

        if (inscritRepository.findByKey(cleanCode, cleanNum).isPresent()) {
            throw new BusinessException("Cet élève est déjà inscrit à l'UV « " + cleanCode + " » (doublon interdit).");
        }
        if (uv.isFull()) {
            throw new BusinessException("L'UV « " + cleanCode + " » est complète ("
                    + uv.getEnrolledCount() + "/" + uv.getCapacite() + " inscrits).");
        }

        validateNote(note);
        String resolvedStatus = resolveStatus(note, statut);

        Inscrit inscrit = new Inscrit(cleanCode, 0, cleanNum, note, resolvedStatus, LocalDate.now());
        try {
            inscritRepository.create(inscrit);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("Cet élève est déjà inscrit à cette UV.");
            }
            throw ex;
        }
    }

    @Override
    public void updateEnrollment(String uvCode, String studentNumber, BigDecimal note, String statut) {
        Inscrit existing = inscritRepository.findByKey(uvCode, studentNumber)
                .orElseThrow(() -> new BusinessException("Inscription introuvable."));
        validateNote(note);
        String resolvedStatus = resolveStatus(note, statut);

        // Si on réactive une inscription annulée, vérifier que la capacité de l'UV le permet
        if (Inscrit.STATUS_ANNULE.equals(existing.getStatut()) && !Inscrit.STATUS_ANNULE.equals(resolvedStatus)) {
            UV uv = uvRepository.findById(uvCode)
                    .orElseThrow(() -> new BusinessException("UV introuvable : " + uvCode));
            if (uv.isFull()) {
                throw new BusinessException("Impossible de réactiver l'inscription : l'UV « "
                        + uvCode + " » est complète.");
            }
        }
        inscritRepository.updateGradeAndStatus(uvCode, studentNumber, note, resolvedStatus);
    }

    @Override
    public void deleteEnrollment(String uvCode, String studentNumber) {
        if (!inscritRepository.delete(uvCode, studentNumber)) {
            throw new BusinessException("Inscription introuvable ou déjà supprimée.");
        }
    }

    private static void validateNote(BigDecimal note) {
        if (note != null && (note.compareTo(MIN_NOTE) < 0 || note.compareTo(MAX_NOTE) > 0)) {
            throw new BusinessException("La note doit être comprise entre 0 et 20.");
        }
    }

    private static String resolveStatus(BigDecimal note, String requestedStatus) {
        if (requestedStatus != null && !requestedStatus.isBlank()) {
            String normalized = requestedStatus.trim().toUpperCase();
            if (!VALID_STATUSES.contains(normalized)) {
                throw new BusinessException("Statut d'inscription invalide : " + requestedStatus);
            }
            return normalized;
        }
        if (note == null) {
            return Inscrit.STATUS_INSCRIT;
        }
        return note.compareTo(PASS_NOTE) >= 0 ? Inscrit.STATUS_VALIDE : Inscrit.STATUS_AJOURNE;
    }
}
