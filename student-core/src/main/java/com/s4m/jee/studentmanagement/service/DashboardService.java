package com.s4m.jee.studentmanagement.service;

import com.s4m.jee.studentmanagement.domain.DashboardStats;
import com.s4m.jee.studentmanagement.domain.IntegrityAuditReport;

/**
 * Contrat métier fournissant les indicateurs globaux du tableau de bord administrateur,
 * l'audit d'intégrité référentielle et les exports CSV sécurisés.
 */
public interface DashboardService {

    /**
     * Charge l'ensemble des statistiques agrégées du système.
     *
     * @return les statistiques du tableau de bord
     */
    DashboardStats loadStats();

    /**
     * Exécute un contrôle en temps réel de l'intégrité référentielle et des capacités.
     *
     * @return le rapport d'audit complet
     */
    IntegrityAuditReport runIntegrityAudit();

    /**
     * Exporte une entité au format CSV (séparateur point-virgule, échappement RFC 4180 et
     * neutralisation des formules tableur).
     *
     * @param entityType le type d'entité ({@code students}, {@code chambres}, {@code livres}, {@code uvs}, {@code inscrits})
     * @return le contenu CSV complet encodable en UTF-8
     */
    String exportCsv(String entityType);
}
