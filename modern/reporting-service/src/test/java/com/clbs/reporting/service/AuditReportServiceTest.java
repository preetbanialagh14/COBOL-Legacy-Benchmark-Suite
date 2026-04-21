package com.clbs.reporting.service;

import com.clbs.reporting.dto.AuditReport;
import com.clbs.reporting.model.AuditAction;
import com.clbs.reporting.model.AuditRecord;
import com.clbs.reporting.model.AuditStatus;
import com.clbs.reporting.model.AuditType;
import com.clbs.reporting.model.ErrorCategory;
import com.clbs.reporting.model.ErrorLogRecord;
import com.clbs.reporting.repository.AuditLogRepository;
import com.clbs.reporting.repository.ErrorLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuditReportServiceTest {

    private AuditLogRepository auditLogRepository;
    private ErrorLogRepository errorLogRepository;
    private AuditReportService service;

    @BeforeEach
    void setUp() {
        auditLogRepository = mock(AuditLogRepository.class);
        errorLogRepository = mock(ErrorLogRepository.class);
        service = new AuditReportService(auditLogRepository, errorLogRepository);
    }

    @Test
    void testAuditTrailGroupingByTypeAndAction() {
        List<AuditRecord> records = List.of(
                audit(AuditType.TRANSACTION, AuditAction.CREATE, AuditStatus.SUCCESS),
                audit(AuditType.TRANSACTION, AuditAction.CREATE, AuditStatus.SUCCESS),
                audit(AuditType.TRANSACTION, AuditAction.UPDATE, AuditStatus.SUCCESS),
                audit(AuditType.USER_ACTION, AuditAction.LOGIN, AuditStatus.SUCCESS),
                audit(AuditType.USER_ACTION, AuditAction.LOGIN, AuditStatus.FAILURE),
                audit(AuditType.SYSTEM_EVENT, AuditAction.STARTUP, AuditStatus.SUCCESS));
        when(auditLogRepository.findAllByTimestampBetweenOrderByTimestampAsc(any(), any()))
                .thenReturn(records);
        when(errorLogRepository.findAllByTimestampBetweenOrderByTimestampAsc(any(), any()))
                .thenReturn(List.of());

        AuditReport report = service.generate(
                LocalDate.of(2024, 6, 1), LocalDate.of(2024, 6, 1));

        assertThat(report.auditSummary().get(AuditType.TRANSACTION).get(AuditAction.CREATE))
                .isEqualTo(2L);
        assertThat(report.auditSummary().get(AuditType.TRANSACTION).get(AuditAction.UPDATE))
                .isEqualTo(1L);
        assertThat(report.auditSummary().get(AuditType.USER_ACTION).get(AuditAction.LOGIN))
                .isEqualTo(2L);
        assertThat(report.auditSummary().get(AuditType.SYSTEM_EVENT).get(AuditAction.STARTUP))
                .isEqualTo(1L);
    }

    @Test
    void testErrorLogGroupingByProgramAndSeverity() {
        List<ErrorLogRecord> errors = List.of(
                error("RPTPOS00", 8),
                error("RPTPOS00", 8),
                error("RPTPOS00", 4),
                error("RPTAUD00", 12));
        when(auditLogRepository.findAllByTimestampBetweenOrderByTimestampAsc(any(), any()))
                .thenReturn(List.of());
        when(errorLogRepository.findAllByTimestampBetweenOrderByTimestampAsc(any(), any()))
                .thenReturn(errors);

        AuditReport report = service.generate(
                LocalDate.of(2024, 6, 1), LocalDate.of(2024, 6, 1));

        assertThat(report.errorSummary().get("RPTPOS00").get(8)).isEqualTo(2L);
        assertThat(report.errorSummary().get("RPTPOS00").get(4)).isEqualTo(1L);
        assertThat(report.errorSummary().get("RPTAUD00").get(12)).isEqualTo(1L);
    }

    @Test
    void testControlSummaryCountsStatusOutcomes() {
        when(auditLogRepository.findAllByTimestampBetweenOrderByTimestampAsc(any(), any()))
                .thenReturn(List.of(
                        audit(AuditType.USER_ACTION, AuditAction.LOGIN, AuditStatus.SUCCESS),
                        audit(AuditType.USER_ACTION, AuditAction.LOGIN, AuditStatus.FAILURE),
                        audit(AuditType.USER_ACTION, AuditAction.LOGIN, AuditStatus.WARNING),
                        audit(AuditType.USER_ACTION, AuditAction.LOGIN, AuditStatus.SUCCESS)));
        when(errorLogRepository.findAllByTimestampBetweenOrderByTimestampAsc(any(), any()))
                .thenReturn(List.of(error("RPTPOS00", 8)));

        AuditReport report = service.generate(
                LocalDate.of(2024, 6, 1), LocalDate.of(2024, 6, 1));

        AuditReport.ControlSummary control = report.control();
        assertThat(control.totalAuditRecords()).isEqualTo(4L);
        assertThat(control.totalErrorRecords()).isEqualTo(1L);
        assertThat(control.successCount()).isEqualTo(2L);
        assertThat(control.failureCount()).isEqualTo(1L);
        assertThat(control.warningCount()).isEqualTo(1L);
    }

    @Test
    void testEmptyInputsProduceEmptyReport() {
        when(auditLogRepository.findAllByTimestampBetweenOrderByTimestampAsc(any(), any()))
                .thenReturn(List.of());
        when(errorLogRepository.findAllByTimestampBetweenOrderByTimestampAsc(any(), any()))
                .thenReturn(List.of());
        AuditReport report = service.generate(
                LocalDate.of(2024, 6, 1), LocalDate.of(2024, 6, 1));
        assertThat(report.auditLines()).isEmpty();
        assertThat(report.errorLines()).isEmpty();
        assertThat(report.control().totalAuditRecords()).isZero();
    }

    private static AuditRecord audit(AuditType type, AuditAction action, AuditStatus status) {
        AuditRecord r = new AuditRecord();
        r.setTimestamp(Instant.parse("2024-06-01T09:00:00Z"));
        r.setSystemId("SYS01");
        r.setUserId("USER01");
        r.setProgram("RPTPOS00");
        r.setTerminal("TTY1");
        r.setType(type);
        r.setAction(action);
        r.setStatus(status);
        return r;
    }

    private static ErrorLogRecord error(String program, int severity) {
        ErrorLogRecord r = new ErrorLogRecord();
        r.setTimestamp(Instant.parse("2024-06-01T09:00:00Z"));
        r.setProgram(program);
        r.setCategory(ErrorCategory.VALIDATION);
        r.setErrorCode("E001");
        r.setSeverity(severity);
        r.setErrorText("test error");
        return r;
    }
}
