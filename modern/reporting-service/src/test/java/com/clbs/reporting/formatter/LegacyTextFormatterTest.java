package com.clbs.reporting.formatter;

import com.clbs.reporting.dto.PositionReport;
import com.clbs.reporting.dto.StatisticsReport;
import com.clbs.reporting.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class LegacyTextFormatterTest {

    private final LegacyTextFormatter formatter = new LegacyTextFormatter();

    @Test
    void positionReportHasAsteriskBannerAndCentredTitle() {
        PositionReport report = new PositionReport(
                LocalDate.of(2024, 6, 1),
                List.of(new PositionReport.PositionLine(
                        "PF000001", "ACME", new BigDecimal("100.00"),
                        new BigDecimal("1000.00"), new BigDecimal("950.00"),
                        new BigDecimal("5.26"))),
                new PositionReport.Totals(1,
                        new BigDecimal("1000.00"),
                        new BigDecimal("950.00")),
                List.of(),
                emptyActivity(),
                new BigDecimal("5.26"));

        String text = formatter.format(report);
        String[] lines = text.split("\n");
        assertThat(lines[0]).hasSize(LegacyTextFormatter.LINE_WIDTH);
        assertThat(lines[0].chars().allMatch(c -> c == '*')).isTrue();
        assertThat(lines[1].trim()).isEqualTo("DAILY POSITION REPORT");
        assertThat(lines[2]).startsWith("REPORT DATE:   2024-06-01");
        for (String line : lines) {
            if (!line.isEmpty()) {
                assertThat(line).hasSize(LegacyTextFormatter.LINE_WIDTH);
            }
        }
    }

    @Test
    void statisticsReportHasAsteriskBannerAndCentredTitle() {
        StatisticsReport report = new StatisticsReport(
                LocalDate.of(2024, 6, 1),
                new StatisticsReport.Db2Metrics(100L,
                        new BigDecimal("50.00"),
                        new BigDecimal("10.00"),
                        new BigDecimal("0.500")),
                new StatisticsReport.BatchMetrics(10L, 8L, 2L, new BigDecimal("80.00")),
                new StatisticsReport.TrendAnalysis(
                        new BigDecimal("0.500"),
                        new BigDecimal("80.00")));
        String text = formatter.format(report);
        String[] lines = text.split("\n");
        assertThat(lines[0].chars().allMatch(c -> c == '*')).isTrue();
        assertThat(lines[1]).contains("SYSTEM STATISTICS AND PERFORMANCE REPORT");
    }

    private Map<TransactionType, PositionReport.ActivitySummary> emptyActivity() {
        Map<TransactionType, PositionReport.ActivitySummary> activity =
                new EnumMap<>(TransactionType.class);
        for (TransactionType type : TransactionType.values()) {
            activity.put(type, new PositionReport.ActivitySummary(0L, BigDecimal.ZERO));
        }
        return activity;
    }
}
