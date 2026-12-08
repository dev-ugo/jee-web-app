package com.s4m.jee.studentmanagement.service;

import java.util.List;
import java.util.Optional;
import com.s4m.jee.studentmanagement.domain.CascadeReport;
import com.s4m.jee.studentmanagement.domain.Inscrit;
import com.s4m.jee.studentmanagement.domain.UV;
import com.s4m.jee.studentmanagement.persistence.DataAccessException;
import com.s4m.jee.studentmanagement.persistence.InscritRepository;
import com.s4m.jee.studentmanagement.persistence.UvRepository;

/**
 * Implémentation métier de {@link UvService}.
 */
public class UvServiceImpl implements UvService {

    private final UvRepository uvRepository;
    private final InscritRepository inscritRepository;

    /**
     * Construit le service UV avec ses dépôts.
     *
     * @param uvRepository le dépôt des UV
     * @param inscritRepository le dépôt des inscriptions
     */
    public UvServiceImpl(UvRepository uvRepository, InscritRepository inscritRepository) {
        this.uvRepository = uvRepository;
        this.inscritRepository = inscritRepository;
    }

    @Override
    public List<UV> findAll() {
        return uvRepository.findAll();
    }

    @Override
    public Optional<UV> findByCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        return uvRepository.findById(code.trim());
    }

    @Override
    public List<Inscrit> findEnrollments(String code) {
        return inscritRepository.findByUv(code);
    }

    @Override
    public void createUv(UV uv) {
        validateUv(uv);
        if (uvRepository.findById(uv.getCode()).isPresent()) {
            throw new BusinessException("Une UV avec le code « " + uv.getCode() + " » existe déjà.");
        }
        try {
            uvRepository.create(uv);
        } catch (DataAccessException ex) {
            if (ex.isDuplicateKey()) {
                throw new BusinessException("Une UV avec ce code existe déjà.");
            }
            throw ex;
        }
    }

    @Override
    public CascadeReport updateUv(String originalCode, UV updated) {
        validateUv(updated);
        uvRepository.findById(originalCode)
                .orElseThrow(() -> new BusinessException("UV introuvable : " + originalCode));

        boolean renamed = !originalCode.equals(updated.getCode());
        if (renamed && uvRepository.findById(updated.getCode()).isPresent()) {
            throw new BusinessException("Le nouveau code UV « " + updated.getCode() + " » est déjà utilisé.");
        }
        int activeEnrollments = uvRepository.countActiveEnrollments(originalCode);
        if (updated.getCapacite() < activeEnrollments) {
            throw new BusinessException("Impossible de réduire la capacité à " + updated.getCapacite()
                    + " : cette UV compte déjà " + activeEnrollments + " inscrit(s) actif(s).");
        }
        int totalEnrollments = uvRepository.countAllEnrollments(originalCode);
        uvRepository.update(originalCode, updated);

        String summary = renamed
                ? "UV " + originalCode + " renommée en " + updated.getCode()
                        + " — mise à jour propagée en cascade à " + totalEnrollments + " inscription(s)."
                : "UV « " + updated.getCode() + " · " + updated.getIntitule() + " » mise à jour.";
        return new CascadeReport("UPDATE", updated.getCode(), 0, 0,
                renamed ? totalEnrollments : 0, 0, summary);
    }

    @Override
    public CascadeReport deleteUv(String code) {
        UV existing = uvRepository.findById(code)
                .orElseThrow(() -> new BusinessException("UV introuvable : " + code));
        int totalEnrollments = uvRepository.countAllEnrollments(code);
        uvRepository.deleteById(code);

        String summary = "UV « " + existing.getCode() + " · " + existing.getIntitule() + " » supprimée"
                + (totalEnrollments > 0
                        ? " — cascade effectuée : " + totalEnrollments + " inscription(s) supprimée(s)."
                        : ".");
        return new CascadeReport("DELETE", code, 0, 0, totalEnrollments, 0, summary);
    }

    private static void validateUv(UV uv) {
        if (uv == null) {
            throw new BusinessException("Données de l'UV manquantes.");
        }
        if (uv.getCode() == null || uv.getCode().isBlank() || uv.getCode().length() > 50) {
            throw new BusinessException("Le code de l'UV est obligatoire (50 caractères maximum).");
        }
        if (uv.getIntitule() == null || uv.getIntitule().isBlank() || uv.getIntitule().length() > 255) {
            throw new BusinessException("L'intitulé de l'UV est obligatoire (255 caractères maximum).");
        }
        if (uv.getNbh() == null || uv.getNbh() < 1 || uv.getNbh() > 500) {
            throw new BusinessException("Le nombre d'heures doit être compris entre 1 et 500.");
        }
        if (uv.getCredits() < 1 || uv.getCredits() > 30) {
            throw new BusinessException("Les crédits ECTS doivent être compris entre 1 et 30.");
        }
        if (uv.getCapacite() < 1 || uv.getCapacite() > 500) {
            throw new BusinessException("La capacité d'accueil doit être comprise entre 1 et 500 places.");
        }
        if (uv.getCoord() == null || uv.getCoord().isBlank() || uv.getCoord().length() > 255) {
            throw new BusinessException("Le nom du responsable (coordinateur) est obligatoire.");
        }
        uv.setCode(uv.getCode().trim().toUpperCase());
        uv.setIntitule(uv.getIntitule().trim());
        uv.setCoord(uv.getCoord().trim());
    }
}
