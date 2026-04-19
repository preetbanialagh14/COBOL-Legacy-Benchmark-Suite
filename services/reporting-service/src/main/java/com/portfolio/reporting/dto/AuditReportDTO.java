package com.portfolio.reporting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Audit report - replaces the output of RPTAUD00.cbl.
 */
public class AuditReportDTO {

    private LocalDate startDate;
    private LocalDate endDate;
    private AuditSummaryDTO auditSummary = new AuditSummaryDTO();
    private ErrorSummaryDTO errorSummary = new ErrorSummaryDTO();

    // Control summary
    private long totalRecordsProcessed;
    private BigDecimal successRate = BigDecimal.ZERO;

    public AuditReportDTO() {
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public AuditSummaryDTO getAuditSummary() {
        return auditSummary;
    }

    public void setAuditSummary(AuditSummaryDTO auditSummary) {
        this.auditSummary = auditSummary;
    }

    public ErrorSummaryDTO getErrorSummary() {
        return errorSummary;
    }

    public void setErrorSummary(ErrorSummaryDTO errorSummary) {
        this.errorSummary = errorSummary;
    }

    public long getTotalRecordsProcessed() {
        return totalRecordsProcessed;
    }

    public void setTotalRecordsProcessed(long totalRecordsProcessed) {
        this.totalRecordsProcessed = totalRecordsProcessed;
    }

    public BigDecimal getSuccessRate() {
        return successRate;
    }

    public void setSuccessRate(BigDecimal successRate) {
        this.successRate = successRate;
    }
}
