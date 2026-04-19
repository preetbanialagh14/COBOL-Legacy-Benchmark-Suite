package com.portfolio.reporting.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.portfolio.reporting.dto.AuditReportDTO;
import com.portfolio.reporting.dto.PositionReportDTO;
import com.portfolio.reporting.dto.StatisticsReportDTO;
import com.portfolio.reporting.formatter.CsvReportFormatter;
import com.portfolio.reporting.formatter.LegacyReportFormatter;
import com.portfolio.reporting.service.AuditReportService;
import com.portfolio.reporting.service.PositionReportService;
import com.portfolio.reporting.service.StatisticsReportService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReportController.class)
@Import({LegacyReportFormatter.class, CsvReportFormatter.class})
class ReportControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private PositionReportService positionReportService;
    @MockBean private AuditReportService auditReportService;
    @MockBean private StatisticsReportService statisticsReportService;

    @Test
    void positions_json_returnsJsonBody() throws Exception {
        PositionReportDTO dto = new PositionReportDTO();
        dto.setReportDate(LocalDate.of(2024, 6, 1));
        dto.setTotalMarketValue(new BigDecimal("123.45"));
        when(positionReportService.generateDailyPositionReport(any())).thenReturn(dto);

        mockMvc.perform(get("/api/v1/reports/positions/daily?date=2024-06-01"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("application/json"))
                .andExpect(jsonPath("$.reportDate").value("2024-06-01"))
                .andExpect(jsonPath("$.totalMarketValue").value(123.45));
    }

    @Test
    void positions_legacy_returnsPlainText132Chars() throws Exception {
        PositionReportDTO dto = new PositionReportDTO();
        dto.setReportDate(LocalDate.of(2024, 6, 1));
        when(positionReportService.generateDailyPositionReport(any())).thenReturn(dto);

        mockMvc.perform(get("/api/v1/reports/positions/daily"
                        + "?date=2024-06-01&format=legacy"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/plain"))
                .andExpect(content().string(startsWith(
                        "*".repeat(LegacyReportFormatter.LINE_WIDTH))))
                .andExpect(content().string(containsString("DAILY POSITION REPORT")));
    }

    @Test
    void positions_csv_returnsCsv() throws Exception {
        PositionReportDTO dto = new PositionReportDTO();
        dto.setReportDate(LocalDate.of(2024, 6, 1));
        when(positionReportService.generateDailyPositionReport(any())).thenReturn(dto);

        mockMvc.perform(get("/api/v1/reports/positions/daily"
                        + "?date=2024-06-01&format=csv"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", "text/csv"))
                .andExpect(content().string(containsString("report_date,portfolio_id")));
    }

    @Test
    void audit_requiresBothDates() throws Exception {
        mockMvc.perform(get("/api/v1/reports/audit?startDate=2024-06-01"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void audit_json_returnsReport() throws Exception {
        AuditReportDTO dto = new AuditReportDTO();
        dto.setStartDate(LocalDate.of(2024, 6, 1));
        dto.setEndDate(LocalDate.of(2024, 6, 2));
        when(auditReportService.generateAuditReport(any(), any())).thenReturn(dto);

        mockMvc.perform(get("/api/v1/reports/audit"
                        + "?startDate=2024-06-01&endDate=2024-06-02"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.startDate").value("2024-06-01"));
    }

    @Test
    void statistics_unknownFormat_returns400() throws Exception {
        StatisticsReportDTO dto = new StatisticsReportDTO();
        dto.setReportDate(LocalDate.of(2024, 6, 1));
        when(statisticsReportService.generateStatisticsReport(any())).thenReturn(dto);

        mockMvc.perform(get("/api/v1/reports/statistics"
                        + "?date=2024-06-01&format=xml"))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("X-Return-Code-Status", "WARNING"));
    }
}
