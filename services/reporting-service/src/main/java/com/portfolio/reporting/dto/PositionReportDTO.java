package com.portfolio.reporting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Daily position report - replaces the output of RPTPOS00.cbl.
 */
public class PositionReportDTO {

    private LocalDate reportDate;
    private List<PositionDetailDTO> positionDetails = new ArrayList<>();
    private List<TransactionSummaryDTO> transactionSummary = new ArrayList<>();

    // Totals
    private BigDecimal totalMarketValue = BigDecimal.ZERO;
    private BigDecimal totalCostBasis = BigDecimal.ZERO;
    private BigDecimal totalGainLoss = BigDecimal.ZERO;

    // Exceptions - positions with >10% change or negative values
    private List<PositionDetailDTO> exceptions = new ArrayList<>();

    // Metrics
    private int totalPositions;
    private int activeCount;
    private int closedCount;

    public PositionReportDTO() {
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    public List<PositionDetailDTO> getPositionDetails() {
        return positionDetails;
    }

    public void setPositionDetails(List<PositionDetailDTO> positionDetails) {
        this.positionDetails = positionDetails;
    }

    public List<TransactionSummaryDTO> getTransactionSummary() {
        return transactionSummary;
    }

    public void setTransactionSummary(List<TransactionSummaryDTO> transactionSummary) {
        this.transactionSummary = transactionSummary;
    }

    public BigDecimal getTotalMarketValue() {
        return totalMarketValue;
    }

    public void setTotalMarketValue(BigDecimal totalMarketValue) {
        this.totalMarketValue = totalMarketValue;
    }

    public BigDecimal getTotalCostBasis() {
        return totalCostBasis;
    }

    public void setTotalCostBasis(BigDecimal totalCostBasis) {
        this.totalCostBasis = totalCostBasis;
    }

    public BigDecimal getTotalGainLoss() {
        return totalGainLoss;
    }

    public void setTotalGainLoss(BigDecimal totalGainLoss) {
        this.totalGainLoss = totalGainLoss;
    }

    public List<PositionDetailDTO> getExceptions() {
        return exceptions;
    }

    public void setExceptions(List<PositionDetailDTO> exceptions) {
        this.exceptions = exceptions;
    }

    public int getTotalPositions() {
        return totalPositions;
    }

    public void setTotalPositions(int totalPositions) {
        this.totalPositions = totalPositions;
    }

    public int getActiveCount() {
        return activeCount;
    }

    public void setActiveCount(int activeCount) {
        this.activeCount = activeCount;
    }

    public int getClosedCount() {
        return closedCount;
    }

    public void setClosedCount(int closedCount) {
        this.closedCount = closedCount;
    }
}
