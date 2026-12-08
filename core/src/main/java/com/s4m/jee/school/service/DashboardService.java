package com.s4m.jee.school.service;

import com.s4m.jee.school.domain.DashboardStats;
import com.s4m.jee.school.domain.IntegrityAuditReport;

/**
 * Business service contract for admin dashboard metrics, referential integrity audits, and CSV exports.
 */
public interface DashboardService {

    /**
     * Loads global metrics across all school entities.
     *
     * @return aggregated dashboard statistics
     */
    DashboardStats loadStats();

    /**
     * Executes a live referential integrity and capacity audit.
     *
     * @return the integrity audit report
     */
    IntegrityAuditReport runIntegrityAudit();

    /**
     * Generates a formula-safe CSV export for the requested entity type.
     *
     * @param entityType one of {@code students}, {@code rooms}, {@code books}, {@code courses}, or {@code enrollments}
     * @return the UTF-8 CSV content
     */
    String exportCsv(String entityType);
}
