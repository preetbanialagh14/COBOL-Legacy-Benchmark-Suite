package com.clbs.reporting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Structured result of {@code StatisticsReportService}, replacing the
 * 132-char report record written by {@code RPTSTA00.cbl}.
 */
public record StatisticsReport(
        LocalDate reportDate,
        Db2Metrics db2,
        BatchMetrics batch,
        TrendAnalysis trend) {

    public record Db2Metrics(
            long calls,
            BigDecimal elapsed,
            BigDecimal cpu,
            BigDecimal avgResponse) {
    }

    public record BatchMetrics(
            long totalJobs,
            long successCount,
            long failedCount,
            BigDecimal successRate) {
    }

    public record TrendAnalysis(
            BigDecimal db2AvgResponseLast7d,
            BigDecimal batchSuccessRateLast7d) {
    }
}
