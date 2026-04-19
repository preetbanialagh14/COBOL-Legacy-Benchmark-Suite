package com.portfolio.reporting.controller;

import com.portfolio.reporting.ReportingServiceApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.equalTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = ReportingServiceApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReportControllerTest {

    @Autowired MockMvc mvc;

    @MockBean com.portfolio.reporting.service.PositionReportService positionService;
    @MockBean com.portfolio.reporting.service.AuditReportService auditService;
    @MockBean com.portfolio.reporting.service.StatisticsReportService statsService;

    @Test
    void health_returnsUp() throws Exception {
        mvc.perform(get("/api/v1/reports/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", equalTo("UP")))
                .andExpect(jsonPath("$.cobolMapping.positions", equalTo("RPTPOS00")));
    }

    @Test
    void positionsEndpoint_returnsJson() throws Exception {
        when(positionService.generateDailyPositionReport(any())).thenReturn(
                new com.portfolio.reporting.dto.PositionReport(
                        new com.portfolio.reporting.dto.PositionReport.ReportHeader(
                                "T", java.time.LocalDate.parse("2024-04-09"),
                                java.time.LocalDateTime.parse("2024-04-09T10:00:00"),
                                "RPTPOS00"),
                        java.util.List.of(),
                        new com.portfolio.reporting.dto.PositionReport.TransactionSummary(
                                0, 0, 0, 0, 0,
                                java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO,
                                java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO),
                        java.util.List.of(),
                        new com.portfolio.reporting.dto.PositionReport.PerformanceMetrics(
                                java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO,
                                java.math.BigDecimal.ZERO, 0, 0, 0)
                )
        );

        mvc.perform(get("/api/v1/reports/positions").param("date", "2024-04-09"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.header.sourceProgram", equalTo("RPTPOS00")));
    }

    @Test
    void positionsExport_returnsCsv() throws Exception {
        when(positionService.generateDailyPositionReport(any())).thenReturn(
                new com.portfolio.reporting.dto.PositionReport(
                        new com.portfolio.reporting.dto.PositionReport.ReportHeader(
                                "T", java.time.LocalDate.parse("2024-04-09"),
                                java.time.LocalDateTime.parse("2024-04-09T10:00:00"),
                                "RPTPOS00"),
                        java.util.List.of(),
                        new com.portfolio.reporting.dto.PositionReport.TransactionSummary(
                                0, 0, 0, 0, 0,
                                java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO,
                                java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO),
                        java.util.List.of(),
                        new com.portfolio.reporting.dto.PositionReport.PerformanceMetrics(
                                java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO,
                                java.math.BigDecimal.ZERO, 0, 0, 0)
                )
        );

        mvc.perform(get("/api/v1/reports/positions/export")
                        .param("date", "2024-04-09").param("format", "csv"))
                .andExpect(status().isOk());
    }
}
