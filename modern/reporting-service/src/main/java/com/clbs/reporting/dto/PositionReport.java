package com.clbs.reporting.dto;

import com.clbs.reporting.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Structured result of {@code PositionReportService}, replacing the flat 132-char
 * report record written by {@code RPTPOS00.cbl}.
 *
 * <p>The {@code lines} list preserves the legacy row-oriented view; {@code totals},
 * {@code exceptions}, and {@code metrics} correspond to the three sub-paragraphs
 * of {@code 2300-WRITE-SUMMARY}.</p>
 */
public record PositionReport(
        LocalDate reportDate,
        List<PositionLine> lines,
        Totals totals,
        List<String> exceptions,
        Map<TransactionType, ActivitySummary> activity,
        BigDecimal changePctTotal) {

    public record PositionLine(
            String portfolioId,
            String description,
            BigDecimal quantity,
            BigDecimal currentValue,
            BigDecimal previousValue,
            BigDecimal changePct) {
    }

    public record Totals(
            int positionCount,
            BigDecimal totalMarketValue,
            BigDecimal totalCostBasis) {
    }

    public record ActivitySummary(
            long count,
            BigDecimal amount) {
    }
}
