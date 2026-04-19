package com.portfolio.reporting.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.portfolio.reporting.dto.AuditReportDTO;
import com.portfolio.reporting.entity.AuditAction;
import com.portfolio.reporting.entity.AuditEntry;
import com.portfolio.reporting.entity.AuditStatus;
import com.portfolio.reporting.entity.AuditType;
import com.portfolio.reporting.entity.ErrorLogEntry;
import com.portfolio.reporting.repository.AuditEntryRepository;
import com.portfolio.reporting.repository.ErrorLogRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AuditReportServiceTest {

    private static final LocalDate START = LocalDate.of(2024, 6, 1);
    private static final LocalDate END = LocalDate.of(2024, 6, 2);

    @Mock private AuditEntryRepository auditEntryRepository;
    @Mock private ErrorLogRepository errorLogRepository;
    @InjectMocks private AuditReportService service;

    @Test
    void generate_aggregatesCountsAndSuccessRate() {
        when(auditEntryRepository.findByTimestampBetween(
                ArgumentMatchers.any(), ArgumentMatchers.any()))
                .thenReturn(List.of(
                        audit(AuditType.TRANSACTION, AuditAction.CREATE, AuditStatus.SUCCESS),
                        audit(AuditType.TRANSACTION, AuditAction.UPDATE, AuditStatus.SUCCESS),
                        audit(AuditType.USER_ACTION, AuditAction.LOGIN, AuditStatus.SUCCESS),
                        audit(AuditType.SYSTEM_EVENT, AuditAction.STARTUP, AuditStatus.FAILURE)));
        when(errorLogRepository.findByProcessDateBetween(START, END))
                .thenReturn(List.of(
                        error("RPTPOS00", 8),
                        error("RPTAUD00", 12),
                        error("RPTPOS00", 8)));

        AuditReportDTO r = service.generateAuditReport(START, END);

        assertThat(r.getAuditSummary().getTotalEntries()).isEqualTo(4);
        assertThat(r.getAuditSummary().getCountsByType())
                .containsEntry("TRANSACTION", 2L)
                .containsEntry("USER_ACTION", 1L)
                .containsEntry("SYSTEM_EVENT", 1L);
        assertThat(r.getAuditSummary().getCountsByStatus())
                .containsEntry("SUCCESS", 3L)
                .containsEntry("FAILURE", 1L);
        assertThat(r.getErrorSummary().getTotalErrors()).isEqualTo(3);
        assertThat(r.getErrorSummary().getCountsBySeverity())
                .containsEntry(8, 2L)
                .containsEntry(12, 1L);
        assertThat(r.getErrorSummary().getCountsByProgram())
                .containsEntry("RPTPOS00", 2L)
                .containsEntry("RPTAUD00", 1L);
        assertThat(r.getTotalRecordsProcessed()).isEqualTo(7);
        assertThat(r.getSuccessRate())
                .isEqualByComparingTo(new BigDecimal("75.00"));
    }

    @Test
    void generate_handlesEmptyInputs() {
        when(auditEntryRepository.findByTimestampBetween(
                ArgumentMatchers.any(), ArgumentMatchers.any()))
                .thenReturn(List.of());
        when(errorLogRepository.findByProcessDateBetween(START, END))
                .thenReturn(List.of());

        AuditReportDTO r = service.generateAuditReport(START, END);
        assertThat(r.getAuditSummary().getTotalEntries()).isZero();
        assertThat(r.getErrorSummary().getTotalErrors()).isZero();
        assertThat(r.getSuccessRate()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    private static AuditEntry audit(AuditType type, AuditAction action, AuditStatus status) {
        AuditEntry a = new AuditEntry();
        a.setTimestamp(LocalDateTime.of(START, LocalTime.NOON));
        a.setSystemId("SYS1");
        a.setUserId("TEST");
        a.setProgram("RPTPOS00");
        a.setType(type);
        a.setAction(action);
        a.setStatus(status);
        return a;
    }

    private static ErrorLogEntry error(String program, int severity) {
        ErrorLogEntry e = new ErrorLogEntry();
        e.setErrorTimestamp(LocalDateTime.of(START, LocalTime.NOON));
        e.setProgramId(program);
        e.setErrorType("E");
        e.setErrorSeverity(severity);
        e.setErrorCode("ERR0001");
        e.setErrorMessage("boom");
        e.setProcessDate(START);
        e.setProcessTime(LocalTime.NOON);
        e.setUserId("TEST");
        return e;
    }
}
