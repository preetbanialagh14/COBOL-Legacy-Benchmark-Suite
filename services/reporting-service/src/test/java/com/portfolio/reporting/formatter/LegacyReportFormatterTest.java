package com.portfolio.reporting.formatter;

import static org.assertj.core.api.Assertions.assertThat;

import com.portfolio.reporting.dto.AuditReportDTO;
import com.portfolio.reporting.dto.PositionDetailDTO;
import com.portfolio.reporting.dto.PositionReportDTO;
import com.portfolio.reporting.dto.StatisticsReportDTO;
import com.portfolio.reporting.dto.TransactionSummaryDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class LegacyReportFormatterTest {

    private final LegacyReportFormatter formatter = new LegacyReportFormatter();

    @Test
    void positionReport_lines_are132CharsWide() {
        PositionReportDTO r = new PositionReportDTO();
        r.setReportDate(LocalDate.of(2024, 6, 1));
        PositionDetailDTO d = new PositionDetailDTO();
        d.setPortfolioId("P0000001");
        d.setInvestmentId("INV0000001");
        d.setDescription("LONG A");
        d.setQuantity(new BigDecimal("10"));
        d.setMarketValue(new BigDecimal("120.00"));
        d.setPreviousValue(new BigDecimal("100.00"));
        d.setCostBasis(new BigDecimal("100.00"));
        d.setChangePercent(new BigDecimal("20.00"));
        d.setStatus("ACTIVE");
        r.setPositionDetails(List.of(d));
        r.setTransactionSummary(List.of(new TransactionSummaryDTO(
                "BU", 1, new BigDecimal("100"))));
        r.setTotalMarketValue(new BigDecimal("120"));
        r.setTotalCostBasis(new BigDecimal("100"));
        r.setTotalGainLoss(new BigDecimal("20"));
        r.setTotalPositions(1);
        r.setActiveCount(1);

        String out = formatter.formatPositionReport(r);
        assertAllLines132(out);
        assertThat(out).startsWith("*".repeat(LegacyReportFormatter.LINE_WIDTH));
        assertThat(out).contains("DAILY POSITION REPORT");
        assertThat(out).contains("REPORT DATE:   2024-06-01");
        assertThat(out).contains("P0000001");
        assertThat(out).contains("LONG A");
    }

    @Test
    void auditReport_lines_are132CharsWide() {
        AuditReportDTO r = new AuditReportDTO();
        r.setStartDate(LocalDate.of(2024, 6, 1));
        r.setEndDate(LocalDate.of(2024, 6, 2));
        r.getAuditSummary().getCountsByType().put("TRANSACTION", 3L);
        r.getErrorSummary().getCountsBySeverity().put(8, 2L);
        r.setSuccessRate(new BigDecimal("90.00"));
        r.setTotalRecordsProcessed(5);

        String out = formatter.formatAuditReport(r);
        assertAllLines132(out);
        assertThat(out).contains("SYSTEM AUDIT REPORT");
        assertThat(out).contains("AUDIT SUMMARY");
        assertThat(out).contains("ERROR SUMMARY");
        assertThat(out).contains("CONTROL SUMMARY");
    }

    @Test
    void statisticsReport_lines_are132CharsWide() {
        StatisticsReportDTO r = new StatisticsReportDTO();
        r.setReportDate(LocalDate.of(2024, 6, 1));
        r.getDb2Metrics().setTotalCalls(1234);
        r.getDb2Metrics().setAvgResponseTime(new BigDecimal("2.345"));
        r.getBatchMetrics().setTotalJobs(10);
        r.getBatchMetrics().setSuccessCount(9);
        r.getBatchMetrics().setFailedCount(1);
        r.getBatchMetrics().setSuccessRate(new BigDecimal("90.00"));

        String out = formatter.formatStatisticsReport(r);
        assertAllLines132(out);
        assertThat(out).contains("SYSTEM STATISTICS AND PERFORMANCE REPORT");
        assertThat(out).contains("DB2 CALLS:");
        assertThat(out).contains("BATCH JOBS:");
        assertThat(out).contains("SUCCESS RATE:");
    }

    @Test
    void padLine_truncatesAndPads() {
        assertThat(LegacyReportFormatter.padLine("abc").length())
                .isEqualTo(LegacyReportFormatter.LINE_WIDTH);
        String big = "x".repeat(200);
        assertThat(LegacyReportFormatter.padLine(big).length())
                .isEqualTo(LegacyReportFormatter.LINE_WIDTH);
    }

    private static void assertAllLines132(String out) {
        for (String line : out.split("\n", -1)) {
            if (line.isEmpty()) {
                continue;
            }
            assertThat(line.length())
                    .as("line should be exactly 132 chars: '%s' (len=%d)",
                            line, line.length())
                    .isEqualTo(LegacyReportFormatter.LINE_WIDTH);
        }
    }
}
