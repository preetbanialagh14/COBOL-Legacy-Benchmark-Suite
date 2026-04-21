package com.clbs.reporting.service;

import com.clbs.reporting.dto.AuditReport;
import com.clbs.reporting.model.AuditAction;
import com.clbs.reporting.model.AuditRecord;
import com.clbs.reporting.model.AuditStatus;
import com.clbs.reporting.model.AuditType;
import com.clbs.reporting.model.ErrorLogRecord;
import com.clbs.reporting.repository.AuditLogRepository;
import com.clbs.reporting.repository.ErrorLogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Modern replacement for {@code RPTAUD00.cbl} &mdash; System Audit Report.
 *
 * <p>Preserves the COBOL control flow:
 * <ol>
 *   <li>2100-PROCESS-AUDIT-TRAIL &rarr; {@link #loadAudit}</li>
 *   <li>2200-PROCESS-ERROR-LOG &rarr; {@link #loadErrors}</li>
 *   <li>2300-WRITE-SUMMARY &rarr; {@link #generate} (audit/error/control summaries)</li>
 * </ol>
 */
@Service
public class AuditReportService {

    private final AuditLogRepository auditLogRepository;
    private final ErrorLogRepository errorLogRepository;

    public AuditReportService(AuditLogRepository auditLogRepository,
                              ErrorLogRepository errorLogRepository) {
        this.auditLogRepository = auditLogRepository;
        this.errorLogRepository = errorLogRepository;
    }

    @Transactional(readOnly = true)
    public AuditReport generate(LocalDate fromDate, LocalDate toDate) {
        Instant from = fromDate.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant to = toDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        List<AuditRecord> auditRecords = loadAudit(from, to);
        List<ErrorLogRecord> errorRecords = loadErrors(from, to);

        Map<AuditType, Map<AuditAction, Long>> auditSummary = summarizeAudit(auditRecords);
        Map<String, Map<Integer, Long>> errorSummary = summarizeErrors(errorRecords);

        List<AuditReport.AuditLine> auditLines = new ArrayList<>(auditRecords.size());
        long success = 0;
        long failure = 0;
        long warning = 0;
        for (AuditRecord a : auditRecords) {
            auditLines.add(new AuditReport.AuditLine(
                    a.getTimestamp(), a.getProgram(), a.getType(), a.getAction(),
                    a.getMessage()));
            if (a.getStatus() == AuditStatus.SUCCESS) {
                success++;
            } else if (a.getStatus() == AuditStatus.FAILURE) {
                failure++;
            } else if (a.getStatus() == AuditStatus.WARNING) {
                warning++;
            }
        }

        List<AuditReport.ErrorLine> errorLines = new ArrayList<>(errorRecords.size());
        for (ErrorLogRecord e : errorRecords) {
            errorLines.add(new AuditReport.ErrorLine(
                    e.getTimestamp(), e.getProgram(), e.getErrorCode(),
                    e.getSeverity(), e.getErrorText()));
        }

        AuditReport.ControlSummary control = new AuditReport.ControlSummary(
                auditRecords.size(), errorRecords.size(), success, failure, warning);

        return new AuditReport(toDate, from, to, auditSummary, auditLines,
                errorSummary, errorLines, control);
    }

    List<AuditRecord> loadAudit(Instant from, Instant to) {
        return auditLogRepository.findAllByTimestampBetweenOrderByTimestampAsc(from, to);
    }

    List<ErrorLogRecord> loadErrors(Instant from, Instant to) {
        return errorLogRepository.findAllByTimestampBetweenOrderByTimestampAsc(from, to);
    }

    /** Groups audit records by {@link AuditType} then {@link AuditAction}. */
    Map<AuditType, Map<AuditAction, Long>> summarizeAudit(List<AuditRecord> records) {
        Map<AuditType, Map<AuditAction, Long>> summary = new EnumMap<>(AuditType.class);
        for (AuditRecord r : records) {
            Map<AuditAction, Long> byAction = summary.computeIfAbsent(
                    r.getType(), k -> new EnumMap<>(AuditAction.class));
            byAction.merge(r.getAction(), 1L, Long::sum);
        }
        return summary;
    }

    /** Groups error records by program then severity code. */
    Map<String, Map<Integer, Long>> summarizeErrors(List<ErrorLogRecord> records) {
        Map<String, Map<Integer, Long>> summary = new HashMap<>();
        for (ErrorLogRecord r : records) {
            Map<Integer, Long> bySeverity = summary.computeIfAbsent(
                    r.getProgram(), k -> new TreeMap<>());
            bySeverity.merge(r.getSeverity() == null ? 0 : r.getSeverity(),
                    1L, Long::sum);
        }
        return summary;
    }
}
