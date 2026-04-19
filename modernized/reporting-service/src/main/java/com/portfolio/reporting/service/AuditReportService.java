package com.portfolio.reporting.service;

import com.portfolio.reporting.dto.AuditReport;
import com.portfolio.reporting.dto.AuditReport.AuditTrailSummary;
import com.portfolio.reporting.dto.AuditReport.ControlSummary;
import com.portfolio.reporting.dto.AuditReport.ErrorSummary;
import com.portfolio.reporting.dto.PositionReport.ReportHeader;
import com.portfolio.reporting.model.AuditRecord;
import com.portfolio.reporting.model.ErrorRecord;
import com.portfolio.reporting.repository.AuditRepository;
import com.portfolio.reporting.repository.ErrorLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Translation of RPTAUD00.cbl (Audit Report Generator).
 *
 * COBOL flow:
 *   2100-PROCESS-AUDIT-TRAIL: read / summarize audit records
 *   2200-PROCESS-ERROR-LOG:   read / summarize error records
 *   2330-WRITE-CONTROL-SUMMARY: verify audit counts against expected totals
 */
@Service
public class AuditReportService {

    private static final Logger log = LoggerFactory.getLogger(AuditReportService.class);
    private static final String SOURCE_PROGRAM = "RPTAUD00";

    private final AuditRepository auditRepository;
    private final ErrorLogRepository errorLogRepository;

    public AuditReportService(AuditRepository auditRepository,
                              ErrorLogRepository errorLogRepository) {
        this.auditRepository = auditRepository;
        this.errorLogRepository = errorLogRepository;
    }

    @Transactional(readOnly = true)
    public AuditReport generateAuditReport(LocalDate reportDate) {
        log.info("Generating audit report for {}", reportDate);

        LocalDateTime start = reportDate.atStartOfDay();
        LocalDateTime end = reportDate.plusDays(1).atStartOfDay();

        List<AuditRecord> audits = auditRepository.findByTimestampBetween(start, end);
        List<ErrorRecord> errors = errorLogRepository.findByErrorDate(reportDate);

        AuditTrailSummary trail = summarizeAudits(audits);
        ErrorSummary errorSummary = summarizeErrors(errors);
        ControlSummary control = buildControlSummary(reportDate, trail);

        return new AuditReport(
                new ReportHeader("SYSTEM AUDIT REPORT", reportDate, LocalDateTime.now(), SOURCE_PROGRAM),
                trail,
                errorSummary,
                control
        );
    }

    public AuditTrailSummary summarizeAudits(List<AuditRecord> audits) {
        Map<String, Long> byType = new EnumMap<>(AuditRecord.AuditType.class).getClass().isEnum()
                ? new HashMap<>() : new HashMap<>();
        Map<String, Long> byAction = new HashMap<>();
        long success = 0, failure = 0, warning = 0;

        for (AuditRecord a : audits) {
            if (a.getType() != null) {
                byType.merge(a.getType().name(), 1L, Long::sum);
            }
            if (a.getAction() != null) {
                byAction.merge(a.getAction().name(), 1L, Long::sum);
            }
            if (a.getStatus() != null) {
                switch (a.getStatus()) {
                    case SUCCESS -> success++;
                    case FAILURE -> failure++;
                    case WARNING -> warning++;
                }
            }
        }
        return new AuditTrailSummary(audits.size(), success, failure, warning, byType, byAction);
    }

    public ErrorSummary summarizeErrors(List<ErrorRecord> errors) {
        Map<String, Long> byCategory = new HashMap<>();
        Map<Integer, Long> bySeverity = new HashMap<>();
        for (ErrorRecord e : errors) {
            if (e.getCategory() != null) {
                byCategory.merge(e.getCategory(), 1L, Long::sum);
            }
            bySeverity.merge(e.getSeverity(), 1L, Long::sum);
        }
        return new ErrorSummary(errors.size(), byCategory, bySeverity);
    }

    /**
     * Control verification: cross-references actual audit counts against
     * the sum of success + failure + warning.  A mismatch implies dropped
     * records (e.g. a type that slipped through without a status).
     */
    public ControlSummary buildControlSummary(LocalDate date, AuditTrailSummary trail) {
        long expected = trail.successCount() + trail.failureCount() + trail.warningCount();
        long actual = trail.totalRecords();
        long mismatch = actual - expected;
        return new ControlSummary(date, expected, actual, mismatch, mismatch == 0, LocalDateTime.now());
    }
}
