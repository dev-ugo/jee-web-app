package com.s4m.jee.studentmanagement.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.EmpruntHistorique;
import com.s4m.jee.studentmanagement.domain.Livre;
import com.s4m.jee.studentmanagement.domain.Student;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.persistence.LivreRepository;
import com.s4m.jee.studentmanagement.persistence.StudentRepository;

/**
 * Implémentation métier de {@link LivreService}.
 */
public class LivreServiceImpl implements LivreService {

    private final LivreRepository livreRepository;
    private final StudentRepository studentRepository;

    /**
     * Construit le service livre avec ses dépôts.
     *
     * @param livreRepository le dépôt des livres
     * @param studentRepository le dépôt des élèves
     */
    public LivreServiceImpl(LivreRepository livreRepository, StudentRepository studentRepository) {
        this.livreRepository = livreRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public List<Livre> search(String keyword, String availability) {
        return livreRepository.search(keyword, availability);
    }

    @Override
    public List<Livre> findAll() {
        return livreRepository.findAll();
    }

    @Override
    public Optional<Livre> findByCote(String cote) {
        if (cote == null || cote.isBlank()) {
            return Optional.empty();
        }
        return livreRepository.findById(cote.trim());
    }

    @Override
    public List<EmpruntHistorique> findHistory(String cote) {
        return livreRepository.findHistoryByCote(cote);
    }

    @Override
    public List<EmpruntHistorique> findRecentHistory(int limit) {
        return livreRepository.findRecentHistory(limit);
    }

    @Override
    public void createLivre(Livre livre) {
        validateLivre(livre);
        if (livreRepository.findById(livre.getCote()).isPresent()) {
            throw new BusinessException("Un livre avec la cote « " + livre.getCote() + " » existe déjà.");
        }
        try {
            livreRepository.create(livre);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("Un livre avec cette cote existe déjà.");
            }
            throw ex;
        }
    }

    @Override
    public CascadeReport updateLivre(String originalCote, Livre updated) {
        validateLivre(updated);
        livreRepository.findById(originalCote)
                .orElseThrow(() -> new BusinessException("Livre introuvable : " + originalCote));

        boolean renamed = !originalCote.equals(updated.getCote());
        if (renamed && livreRepository.findById(updated.getCote()).isPresent()) {
            throw new BusinessException("La nouvelle cote « " + updated.getCote() + " » existe déjà.");
        }
        int historyCount = livreRepository.countHistoryByCote(originalCote);
        livreRepository.update(originalCote, updated);

        String summary = renamed
                ? "Cote du livre modifiée (" + originalCote + " → " + updated.getCote()
                        + ") — propagation en cascade sur " + historyCount + " entrée(s) d'historique."
                : "Livre « " + updated.getTitre() + " » mis à jour.";
        return new CascadeReport("UPDATE", updated.getCote(), 0, 1, 0,
                renamed ? historyCount : 0, summary);
    }

    @Override
    public CascadeReport deleteLivre(String cote) {
        Livre existing = livreRepository.findById(cote)
                .orElseThrow(() -> new BusinessException("Livre introuvable : " + cote));
        int historyCount = livreRepository.countHistoryByCote(cote);
        livreRepository.deleteById(cote);

        String summary = "Livre « " + existing.getTitre() + " » (" + cote + ") supprimé"
                + (historyCount > 0
                        ? " — cascade effectuée : " + historyCount + " entrée(s) d'historique supprimée(s)."
                        : ".");
        return new CascadeReport("DELETE", cote, 0, 1, 0, historyCount, summary);
    }

    @Override
    public void borrowLivre(String cote, String studentNumber, LocalDate loanDate) {
        Livre livre = livreRepository.findById(cote)
                .orElseThrow(() -> new BusinessException("Livre introuvable : " + cote));
        if (!livre.isDisponible()) {
            throw new BusinessException("Ce livre est déjà emprunté par "
                    + (livre.getBorrowerName() != null ? livre.getBorrowerName() : livre.getStudentNumber())
                    + " : un livre ne peut pas être emprunté deux fois simultanément.");
        }
        Student student = studentRepository.findById(studentNumber)
                .orElseThrow(() -> new BusinessException("Élève introuvable : " + studentNumber));
        LocalDate effectiveDate = loanDate != null ? loanDate : LocalDate.now();
        boolean borrowed = livreRepository.borrowBook(cote, student.getNumber(), student.getName(), effectiveDate);
        if (!borrowed) {
            throw new BusinessException("Impossible d'emprunter ce livre : il n'est plus disponible.");
        }
    }

    @Override
    public void returnLivre(String cote) {
        Livre livre = livreRepository.findById(cote)
                .orElseThrow(() -> new BusinessException("Livre introuvable : " + cote));
        if (livre.isDisponible()) {
            throw new BusinessException("Ce livre est déjà marqué comme disponible.");
        }
        livreRepository.returnBook(cote, LocalDate.now());
    }

    private static void validateLivre(Livre livre) {
        if (livre == null) {
            throw new BusinessException("Données du livre manquantes.");
        }
        if (livre.getCote() == null || livre.getCote().isBlank() || livre.getCote().length() > 100) {
            throw new BusinessException("La cote du livre est obligatoire (100 caractères maximum).");
        }
        if (livre.getTitre() == null || livre.getTitre().isBlank() || livre.getTitre().length() > 255) {
            throw new BusinessException("Le titre du livre est obligatoire (255 caractères maximum).");
        }
        if (livre.getAuteur() != null && livre.getAuteur().length() > 255) {
            throw new BusinessException("Le nom de l'auteur ne doit pas dépasser 255 caractères.");
        }
        livre.setCote(livre.getCote().trim().toUpperCase());
        livre.setTitre(livre.getTitre().trim());
        livre.setAuteur(livre.getAuteur() != null ? livre.getAuteur().trim() : "");
    }
}
