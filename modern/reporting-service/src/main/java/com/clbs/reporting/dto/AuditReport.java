package com.clbs.reporting.dto;

import com.clbs.reporting.model.AuditAction;
import com.clbs.reporting.model.AuditType;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Structured result of {@code AuditReportService}, replacing the
 * 132-char report record written by {@code RPTAUD00.cbl}.
 */
public record AuditReport(
        LocalDate reportDate,
        Instant from,
        Instant to,
        Map<AuditType, Map<AuditAction, Long>> auditSummary,
        List<AuditLine> auditLines,
        Map<String, Map<Integer, Long>> errorSummary,
        List<ErrorLine> errorLines,
        ControlSummary control) {

    public record AuditLine(
            Instant timestamp,
            String program,
            AuditType type,
            AuditAction action,
            String message) {
    }

    public record ErrorLine(
            Instant timestamp,
            String program,
            String code,
            Integer severity,
            String message) {
    }

    public record ControlSummary(
            long totalAuditRecords,
            long totalErrorRecords,
            long successCount,
            long failureCount,
            long warningCount) {
    }
}
