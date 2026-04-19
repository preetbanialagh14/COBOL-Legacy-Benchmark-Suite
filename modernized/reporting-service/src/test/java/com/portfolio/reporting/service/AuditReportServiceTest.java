package com.portfolio.reporting.service;

import com.portfolio.reporting.dto.AuditReport;
import com.portfolio.reporting.model.AuditRecord;
import com.portfolio.reporting.model.AuditRecord.AuditAction;
import com.portfolio.reporting.model.AuditRecord.AuditStatus;
import com.portfolio.reporting.model.AuditRecord.AuditType;
import com.portfolio.reporting.model.ErrorRecord;
import com.portfolio.reporting.repository.AuditRepository;
import com.portfolio.reporting.repository.ErrorLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuditReportServiceTest {

    private AuditRepository auditRepository;
    private ErrorLogRepository errorLogRepository;
    private AuditReportService service;

    @BeforeEach
    void setUp() {
        auditRepository = mock(AuditRepository.class);
        errorLogRepository = mock(ErrorLogRepository.class);
        service = new AuditReportService(auditRepository, errorLogRepository);
    }

    @Test
    void summarizeAudits_groupsByTypeAndAction() {
        LocalDateTime ts = LocalDateTime.of(2024, 4, 9, 10, 0);
        AuditReport.AuditTrailSummary s = service.summarizeAudits(List.of(
                audit(ts, AuditType.TRANSACTION, AuditAction.CREATE, AuditStatus.SUCCESS),
                audit(ts, AuditType.TRANSACTION, AuditAction.UPDATE, AuditStatus.SUCCESS),
                audit(ts, AuditType.USER_ACTION, AuditAction.LOGIN, AuditStatus.FAILURE),
                audit(ts, AuditType.SYSTEM_EVENT, AuditAction.STARTUP, AuditStatus.WARNING)
        ));

        assertThat(s.totalRecords()).isEqualTo(4);
        assertThat(s.successCount()).isEqualTo(2);
        assertThat(s.failureCount()).isEqualTo(1);
        assertThat(s.warningCount()).isEqualTo(1);
        assertThat(s.byType()).containsEntry("TRANSACTION", 2L);
        assertThat(s.byType()).containsEntry("USER_ACTION", 1L);
        assertThat(s.byAction()).containsEntry("CREATE", 1L);
    }

    @Test
    void summarizeErrors_groupsByCategoryAndSeverity() {
        AuditReport.ErrorSummary s = service.summarizeErrors(List.of(
                err("VS", 8),
                err("VS", 4),
                err("VL", 12)
        ));
        assertThat(s.totalErrors()).isEqualTo(3);
        assertThat(s.byCategory()).containsEntry("VS", 2L);
        assertThat(s.byCategory()).containsEntry("VL", 1L);
        assertThat(s.bySeverity()).containsEntry(8, 1L);
        assertThat(s.bySeverity()).containsEntry(12, 1L);
    }

    @Test
    void controlSummary_reconciledWhenStatusCountsMatchTotal() {
        LocalDate date = LocalDate.of(2024, 4, 9);
        AuditReport.AuditTrailSummary trail = new AuditReport.AuditTrailSummary(
                3, 2, 1, 0, java.util.Map.of(), java.util.Map.of());
        AuditReport.ControlSummary ctrl = service.buildControlSummary(date, trail);
        assertThat(ctrl.reconciled()).isTrue();
        assertThat(ctrl.mismatch()).isZero();
    }

    @Test
    void generateAuditReport_queriesDateWindow() {
        LocalDate date = LocalDate.of(2024, 4, 9);
        when(auditRepository.findByTimestampBetween(any(), any())).thenReturn(List.of());
        when(errorLogRepository.findByErrorDate(eq(date))).thenReturn(List.of());

        AuditReport report = service.generateAuditReport(date);
        assertThat(report.header().reportDate()).isEqualTo(date);
        assertThat(report.auditTrailSummary().totalRecords()).isZero();
    }

    private AuditRecord audit(LocalDateTime ts, AuditType type, AuditAction action, AuditStatus status) {
        AuditRecord a = new AuditRecord();
        a.setTimestamp(ts);
        a.setType(type);
        a.setAction(action);
        a.setStatus(status);
        return a;
    }

    private ErrorRecord err(String category, int severity) {
        ErrorRecord e = new ErrorRecord();
        e.setErrorDate(LocalDate.of(2024, 4, 9));
        e.setErrorTime(LocalTime.of(8, 0));
        e.setCategory(category);
        e.setSeverity(severity);
        return e;
    }
}
