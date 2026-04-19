package com.portfolio.reporting.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/** Output of AuditReportService.generateAuditReport — translated from RPTAUD00.cbl. */
public record AuditReport(
        PositionReport.ReportHeader header,
        AuditTrailSummary auditTrailSummary,
        ErrorSummary errorSummary,
        ControlSummary controlSummary
) {

    public record AuditTrailSummary(
            long totalRecords,
            long successCount,
            long failureCount,
            long warningCount,
            Map<String, Long> byType,
            Map<String, Long> byAction
    ) {}

    public record ErrorSummary(
            long totalErrors,
            Map<String, Long> byCategory,
            Map<Integer, Long> bySeverity
    ) {}

    public record ControlSummary(
            LocalDate reportDate,
            long auditsExpected,
            long auditsActual,
            long mismatch,
            boolean reconciled,
            LocalDateTime verifiedAt
    ) {}
}
