package com.s4m.jee.studentmanagement.service;

import com.s4m.jee.studentmanagement.domain.Chambre;
import com.s4m.jee.studentmanagement.domain.DashboardStats;
import com.s4m.jee.studentmanagement.domain.Inscrit;
import com.s4m.jee.studentmanagement.domain.IntegrityAuditReport;
import com.s4m.jee.studentmanagement.domain.Livre;
import com.s4m.jee.studentmanagement.domain.Student;
import com.s4m.jee.studentmanagement.domain.UV;
import com.s4m.jee.studentmanagement.persistence.ChambreRepository;
import com.s4m.jee.studentmanagement.persistence.InscritRepository;
import com.s4m.jee.studentmanagement.persistence.IntegrityAuditDao;
import com.s4m.jee.studentmanagement.persistence.LivreRepository;
import com.s4m.jee.studentmanagement.persistence.StudentRepository;
import com.s4m.jee.studentmanagement.persistence.UvRepository;

/**
 * Implémentation métier de {@link DashboardService}.
 */
public class DashboardServiceImpl implements DashboardService {

    private final IntegrityAuditDao auditDao;
    private final StudentRepository studentRepository;
    private final ChambreRepository chambreRepository;
    private final LivreRepository livreRepository;
    private final UvRepository uvRepository;
    private final InscritRepository inscritRepository;

    /**
     * Construit le service de tableau de bord et d'export.
     *
     * @param auditDao le DAO d'audit et statistiques
     * @param studentRepository le dépôt des élèves
     * @param chambreRepository le dépôt des chambres
     * @param livreRepository le dépôt des livres
     * @param uvRepository le dépôt des UV
     * @param inscritRepository le dépôt des inscriptions
     */
    public DashboardServiceImpl(IntegrityAuditDao auditDao, StudentRepository studentRepository,
            ChambreRepository chambreRepository, LivreRepository livreRepository,
            UvRepository uvRepository, InscritRepository inscritRepository) {
        this.auditDao = auditDao;
        this.studentRepository = studentRepository;
        this.chambreRepository = chambreRepository;
        this.livreRepository = livreRepository;
        this.uvRepository = uvRepository;
        this.inscritRepository = inscritRepository;
    }

    @Override
    public DashboardStats loadStats() {
        return auditDao.loadDashboardStats();
    }

    @Override
    public IntegrityAuditReport runIntegrityAudit() {
        return auditDao.runIntegrityAudit();
    }

    @Override
    public String exportCsv(String entityType) {
        StringBuilder sb = new StringBuilder();
        String key = entityType == null ? "" : entityType.trim().toLowerCase();
        switch (key) {
            case "students" -> {
                sb.append("Numero;Nom;Age;Chambre;Adresse\n");
                for (Student s : studentRepository.findAll()) {
                    sb.append(csvCell(s.getNumber())).append(';')
                            .append(csvCell(s.getName())).append(';')
                            .append(s.getAge()).append(';')
                            .append(s.getRoomNumber() > 0 ? s.getRoomNumber() : "").append(';')
                            .append(csvCell(s.getAddress())).append('\n');
                }
            }
            case "chambres" -> {
                sb.append("Numero;Batiment;Prix;Occupants;Capacite\n");
                for (Chambre c : chambreRepository.findAll()) {
                    sb.append(c.getNo()).append(';')
                            .append(csvCell(c.getBatiment())).append(';')
                            .append(c.getPrix()).append(';')
                            .append(c.getOccupantsCount()).append(';')
                            .append(c.getCapacite()).append('\n');
                }
            }
            case "livres" -> {
                sb.append("Cote;Titre;Auteur;Statut;Emprunteur;DatePret\n");
                for (Livre l : livreRepository.findAll()) {
                    sb.append(csvCell(l.getCote())).append(';')
                            .append(csvCell(l.getTitre())).append(';')
                            .append(csvCell(l.getAuteur())).append(';')
                            .append(l.isDisponible() ? "Disponible" : "Emprunte").append(';')
                            .append(csvCell(l.getBorrowerName() != null ? l.getBorrowerName() : l.getStudentNumber())).append(';')
                            .append(l.getDatepret() != null ? l.getDatepret() : "").append('\n');
                }
            }
            case "uvs" -> {
                sb.append("Code;Intitule;Heures;Credits;Inscrits;Capacite;Responsable\n");
                for (UV u : uvRepository.findAll()) {
                    sb.append(csvCell(u.getCode())).append(';')
                            .append(csvCell(u.getIntitule())).append(';')
                            .append(u.getNbh()).append(';')
                            .append(u.getCredits()).append(';')
                            .append(u.getEnrolledCount()).append(';')
                            .append(u.getCapacite()).append(';')
                            .append(csvCell(u.getCoord())).append('\n');
                }
            }
            case "inscrits" -> {
                sb.append("CodeUV;IntituleUV;NumeroEleve;NomEleve;Note;Statut;DateInscription\n");
                for (Inscrit i : inscritRepository.findFiltered(null, null, null)) {
                    sb.append(csvCell(i.getCode())).append(';')
                            .append(csvCell(i.getUvIntitule())).append(';')
                            .append(csvCell(i.getStudentNumber())).append(';')
                            .append(csvCell(i.getStudentName())).append(';')
                            .append(i.getNote() != null ? i.getNote() : "").append(';')
                            .append(csvCell(i.getStatut())).append(';')
                            .append(i.getDateInscription() != null ? i.getDateInscription() : "").append('\n');
                }
            }
            default -> throw new BusinessException("Type d'export CSV non reconnu : " + entityType);
        }
        return sb.toString();
    }

    /**
     * Échappe une cellule CSV selon RFC 4180 et neutralise les formules tableur
     * ({@code =}, {@code +}, {@code -}, {@code @}) contre l'injection CSV.
     *
     * @param raw la valeur brute de cellule
     * @return la cellule CSV sécurisée
     */
    public static String csvCell(String raw) {
        if (raw == null) {
            return "";
        }
        String sanitized = raw.replace('\r', ' ').replace('\n', ' ');
        if (!sanitized.isEmpty()) {
            char first = sanitized.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@') {
                sanitized = "'" + sanitized;
            }
        }
        if (sanitized.contains(";") || sanitized.contains("\"")) {
            return "\"" + sanitized.replace("\"", "\"\"") + "\"";
        }
        return sanitized;
    }
}
