package com.portfolio.reporting.dto;

import java.math.BigDecimal;
import java.util.List;

/** Output of StatisticsReportService.generateStatisticsReport — translated from RPTSTA00.cbl. */
public record StatisticsReport(
        PositionReport.ReportHeader header,
        Db2Metrics db2,
        BatchMetrics batch,
        TrendAnalysis trends
) {

    public record Db2Metrics(
            long totalCalls,
            long totalRowsRead,
            long totalRowsInserted,
            long totalRowsUpdated,
            long totalRowsDeleted,
            long totalCommits,
            long totalRollbacks,
            BigDecimal totalElapsedSeconds,
            BigDecimal totalCpuSeconds,
            BigDecimal totalWaitSeconds,
            BigDecimal averageResponseMillis
    ) {}

    public record BatchMetrics(
            long totalJobs,
            long successfulJobs,
            long failedJobs,
            BigDecimal successRatePct,
            BigDecimal totalElapsedSeconds
    ) {}

    public record TrendAnalysis(
            int windowDays,
            List<DailyPoint> db2Calls,
            List<DailyPoint> batchJobs,
            BigDecimal movingAverageDb2Calls,
            BigDecimal movingAverageBatchJobs
    ) {}

    public record DailyPoint(
            String date,
            BigDecimal value
    ) {}
}
