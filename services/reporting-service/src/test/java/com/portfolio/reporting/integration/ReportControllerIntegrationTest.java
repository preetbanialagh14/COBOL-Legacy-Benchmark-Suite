package com.portfolio.reporting.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.portfolio.reporting.entity.AuditAction;
import com.portfolio.reporting.entity.AuditEntry;
import com.portfolio.reporting.entity.AuditStatus;
import com.portfolio.reporting.entity.AuditType;
import com.portfolio.reporting.entity.BatchJobRecord;
import com.portfolio.reporting.entity.ErrorLogEntry;
import com.portfolio.reporting.entity.Position;
import com.portfolio.reporting.entity.PositionStatus;
import com.portfolio.reporting.entity.Transaction;
import com.portfolio.reporting.entity.TransactionStatus;
import com.portfolio.reporting.entity.TransactionType;
import com.portfolio.reporting.formatter.LegacyReportFormatter;
import com.portfolio.reporting.repository.AuditEntryRepository;
import com.portfolio.reporting.repository.BatchJobRecordRepository;
import com.portfolio.reporting.repository.ErrorLogRepository;
import com.portfolio.reporting.repository.PositionRepository;
import com.portfolio.reporting.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * End-to-end integration test. Spins up a real PostgreSQL instance via
 * Testcontainers, runs Flyway migrations, seeds the schema and hits each
 * controller endpoint.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ReportControllerIntegrationTest {

    private static final LocalDate REPORT_DATE = LocalDate.of(2024, 6, 1);

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:15-alpine")
                    .withDatabaseName("reporting")
                    .withUsername("reporting")
                    .withPassword("reporting");

    @DynamicPropertySource
    static void overrideProps(DynamicPropertyRegistry registry) {
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private PositionRepository positionRepository;
    @Autowired private TransactionRepository transactionRepository;
    @Autowired private AuditEntryRepository auditEntryRepository;
    @Autowired private ErrorLogRepository errorLogRepository;
    @Autowired private BatchJobRecordRepository batchJobRecordRepository;
    @Autowired private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void seed() {
        transactionRepository.deleteAll();
        positionRepository.deleteAll();
        auditEntryRepository.deleteAll();
        errorLogRepository.deleteAll();
        batchJobRecordRepository.deleteAll();
        jdbcTemplate.update("DELETE FROM PORTFOLIO_MASTER");
        jdbcTemplate.update(
                "INSERT INTO PORTFOLIO_MASTER (PORTFOLIO_ID, ACCOUNT_TYPE, "
                        + "BRANCH_ID, CLIENT_ID, PORTFOLIO_NAME, CURRENCY_CODE, "
                        + "RISK_LEVEL, STATUS, OPEN_DATE, LAST_MAINT_DATE, "
                        + "LAST_MAINT_USER) VALUES (?, 'IN', 'NY', 'CL00000001', "
                        + "'Seed', 'USD', 'M', 'A', ?, ?, 'SEED')",
                "P0000001", REPORT_DATE,
                LocalDateTime.of(REPORT_DATE, LocalTime.NOON));

        Position p1 = new Position();
        p1.setPortfolioId("P0000001");
        p1.setInvestmentId("INV0000001");
        p1.setPositionDate(REPORT_DATE);
        p1.setQuantity(new BigDecimal("100.0000"));
        p1.setCostBasis(new BigDecimal("100.00"));
        p1.setMarketValue(new BigDecimal("120.00"));
        p1.setPreviousValue(new BigDecimal("90.00"));
        p1.setCurrencyCode("USD");
        p1.setStatus(PositionStatus.ACTIVE);
        p1.setDescription("LONG A");
        p1.setLastMaintDate(LocalDateTime.of(REPORT_DATE, LocalTime.NOON));
        p1.setLastMaintUser("SEED");
        positionRepository.save(p1);

        Transaction t = new Transaction();
        t.setTransactionId("T0000000000000000001");
        t.setPortfolioId("P0000001");
        t.setTransactionDate(REPORT_DATE);
        t.setTransactionTime(LocalTime.NOON);
        t.setInvestmentId("INV0000001");
        t.setTransactionType(TransactionType.BUY);
        t.setQuantity(new BigDecimal("10.0000"));
        t.setPrice(new BigDecimal("10.0000"));
        t.setAmount(new BigDecimal("100.00"));
        t.setCurrencyCode("USD");
        t.setStatus(TransactionStatus.DONE);
        t.setProcessDate(LocalDateTime.of(REPORT_DATE, LocalTime.NOON));
        t.setProcessUser("SEED");
        transactionRepository.save(t);

        AuditEntry a = new AuditEntry();
        a.setTimestamp(LocalDateTime.of(REPORT_DATE, LocalTime.NOON));
        a.setSystemId("SYS1");
        a.setUserId("SEED");
        a.setProgram("RPTPOS00");
        a.setTerminal("TERM1");
        a.setType(AuditType.TRANSACTION);
        a.setAction(AuditAction.CREATE);
        a.setStatus(AuditStatus.SUCCESS);
        a.setMessage("seed audit");
        auditEntryRepository.save(a);

        ErrorLogEntry e = new ErrorLogEntry();
        e.setErrorTimestamp(LocalDateTime.of(REPORT_DATE, LocalTime.NOON));
        e.setProgramId("RPTPOS00");
        e.setErrorType("E");
        e.setErrorSeverity(8);
        e.setErrorCode("ERR0001");
        e.setErrorMessage("seed error");
        e.setProcessDate(REPORT_DATE);
        e.setProcessTime(LocalTime.NOON);
        e.setUserId("SEED");
        errorLogRepository.save(e);

        BatchJobRecord j = new BatchJobRecord();
        j.setJobName("RPTPOS00");
        j.setProcessDate("20240601");
        j.setSequenceNo(1);
        j.setStatus("D");
        j.setStartTime("010000");
        j.setEndTime("010030");
        j.setReturnCode(0);
        batchJobRecordRepository.save(j);
    }

    @Test
    void positions_json_respondsWithSeedData() throws Exception {
        mockMvc.perform(get("/api/v1/reports/positions/daily?date=2024-06-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportDate").value("2024-06-01"))
                .andExpect(jsonPath("$.totalPositions").value(1))
                .andExpect(jsonPath("$.positionDetails[0].portfolioId")
                        .value("P0000001"));
    }

    @Test
    void positions_legacy_producesFixedWidthReport() throws Exception {
        String body = mockMvc.perform(get("/api/v1/reports/positions/daily"
                        + "?date=2024-06-01&format=legacy"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/plain"))
                .andReturn().getResponse().getContentAsString();
        assertThat(body).contains("DAILY POSITION REPORT");
        assertThat(body).contains("REPORT DATE:   2024-06-01");
        for (String line : body.split("\n", -1)) {
            if (!line.isEmpty()) {
                assertThat(line.length())
                        .isEqualTo(LegacyReportFormatter.LINE_WIDTH);
            }
        }
    }

    @Test
    void audit_json_respondsWithSeedData() throws Exception {
        mockMvc.perform(get("/api/v1/reports/audit"
                        + "?startDate=2024-06-01&endDate=2024-06-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.auditSummary.totalEntries").value(1))
                .andExpect(jsonPath("$.errorSummary.totalErrors").value(1));
    }

    @Test
    void statistics_json_respondsWithSeedData() throws Exception {
        mockMvc.perform(get("/api/v1/reports/statistics?date=2024-06-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.batchMetrics.totalJobs").value(1))
                .andExpect(jsonPath("$.batchMetrics.successCount").value(1))
                .andExpect(jsonPath("$.batchMetrics.avgElapsedTime").value(30.00));
    }

    @Test
    void statistics_csv_producesCsvBody() throws Exception {
        String body = mockMvc.perform(get("/api/v1/reports/statistics"
                        + "?date=2024-06-01&format=csv"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(body).contains("batch_total_jobs,1");
        assertThat(body).contains("batch_success_count,1");
    }
}
