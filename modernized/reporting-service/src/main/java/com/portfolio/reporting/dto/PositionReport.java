package com.portfolio.reporting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Output of PositionReportService.generateDailyPositionReport — translated from RPTPOS00.cbl. */
public record PositionReport(
        ReportHeader header,
        List<PositionDetail> positions,
        TransactionSummary transactionSummary,
        List<PositionException> exceptions,
        PerformanceMetrics metrics
) {

    public record ReportHeader(
            String title,
            LocalDate reportDate,
            LocalDateTime generatedAt,
            String sourceProgram
    ) {}

    public record PositionDetail(
            String portfolioId,
            String investmentId,
            BigDecimal quantity,
            BigDecimal costBasis,
            BigDecimal marketValue,
            BigDecimal previousMarketValue,
            BigDecimal changePercent,
            String currency,
            String status
    ) {}

    public record TransactionSummary(
            long totalTransactions,
            long buyCount,
            long sellCount,
            long transferCount,
            long feeCount,
            BigDecimal buyAmount,
            BigDecimal sellAmount,
            BigDecimal transferAmount,
            BigDecimal feeAmount
    ) {}

    public record PositionException(
            String portfolioId,
            String investmentId,
            String reason
    ) {}

    public record PerformanceMetrics(
            BigDecimal totalMarketValue,
            BigDecimal totalCostBasis,
            BigDecimal weightedAverageReturnPct,
            int totalPositions,
            int activePositions,
            int exceptionCount
    ) {}
}
