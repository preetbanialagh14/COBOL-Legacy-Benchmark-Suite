package com.portfolio.reporting.service;

import com.portfolio.reporting.dto.AuditReportDTO;
import com.portfolio.reporting.dto.AuditSummaryDTO;
import com.portfolio.reporting.dto.ErrorSummaryDTO;
import com.portfolio.reporting.entity.AuditEntry;
import com.portfolio.reporting.entity.AuditStatus;
import com.portfolio.reporting.entity.ErrorLogEntry;
import com.portfolio.reporting.repository.AuditEntryRepository;
import com.portfolio.reporting.repository.ErrorLogRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Translation of {@code src/programs/batch/RPTAUD00.cbl}.
 *
 * <p>COBOL reference (lines 126-137):</p>
 * <ul>
 *   <li>Reads AUDIT-FILE sequentially, summarizes audit trail.</li>
 *   <li>Reads ERROR-FILE sequentially, summarizes errors.</li>
 *   <li>Writes audit summary, error summary, and control summary.</li>
 * </ul>
 */
@Service
public class AuditReportService {

    private final AuditEntryRepository auditEntryRepository;
    private final ErrorLogRepository errorLogRepository;

    public AuditReportService(AuditEntryRepository auditEntryRepository,
                              ErrorLogRepository errorLogRepository) {
        this.auditEntryRepository = auditEntryRepository;
        this.errorLogRepository = errorLogRepository;
    }

    @Transactional(readOnly = true)
    public AuditReportDTO generateAuditReport(LocalDate startDate, LocalDate endDate) {
        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.atTime(LocalTime.MAX);

        List<AuditEntry> audits = auditEntryRepository.findByTimestampBetween(start, end);
        List<ErrorLogEntry> errors =
                errorLogRepository.findByProcessDateBetween(startDate, endDate);

        AuditReportDTO report = new AuditReportDTO();
        report.setStartDate(startDate);
        report.setEndDate(endDate);
        report.setAuditSummary(buildAuditSummary(audits));
        report.setErrorSummary(buildErrorSummary(errors));

        long total = audits.size();
        long success = audits.stream()
                .filter(a -> a.getStatus() == AuditStatus.SUCCESS)
                .count();
        report.setTotalRecordsProcessed(total + errors.size());
        if (total > 0) {
            BigDecimal rate = BigDecimal.valueOf(success)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
            report.setSuccessRate(rate);
        } else {
            report.setSuccessRate(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        return report;
    }

    private AuditSummaryDTO buildAuditSummary(List<AuditEntry> audits) {
        AuditSummaryDTO s = new AuditSummaryDTO();
        s.setTotalEntries(audits.size());

        Map<String, Long> byType = new LinkedHashMap<>();
        Map<String, Long> byAction = new LinkedHashMap<>();
        Map<String, Long> byStatus = new LinkedHashMap<>();

        for (AuditEntry a : audits) {
            if (a.getType() != null) {
                byType.merge(a.getType().name(), 1L, Long::sum);
            }
            if (a.getAction() != null) {
                byAction.merge(a.getAction().name(), 1L, Long::sum);
            }
            if (a.getStatus() != null) {
                byStatus.merge(a.getStatus().name(), 1L, Long::sum);
            }
        }
        s.setCountsByType(byType);
        s.setCountsByAction(byAction);
        s.setCountsByStatus(byStatus);
        return s;
    }

    private ErrorSummaryDTO buildErrorSummary(List<ErrorLogEntry> errors) {
        ErrorSummaryDTO s = new ErrorSummaryDTO();
        s.setTotalErrors(errors.size());

        Map<Integer, Long> bySeverity = new LinkedHashMap<>();
        Map<String, Long> byProgram = new LinkedHashMap<>();
        for (ErrorLogEntry e : errors) {
            bySeverity.merge(e.getErrorSeverity(), 1L, Long::sum);
            if (e.getProgramId() != null) {
                byProgram.merge(e.getProgramId().trim(), 1L, Long::sum);
            }
        }
        s.setCountsBySeverity(bySeverity);
        s.setCountsByProgram(byProgram);
        return s;
    }
}
