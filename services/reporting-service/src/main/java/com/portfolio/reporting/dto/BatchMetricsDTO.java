package com.portfolio.reporting.dto;

import java.math.BigDecimal;

public class BatchMetricsDTO {

    private long totalJobs;
    private long successCount;
    private long failedCount;
    private BigDecimal successRate = BigDecimal.ZERO;
    private BigDecimal avgElapsedTime = BigDecimal.ZERO;

    public BatchMetricsDTO() {
    }

    public long getTotalJobs() {
        return totalJobs;
    }

    public void setTotalJobs(long totalJobs) {
        this.totalJobs = totalJobs;
    }

    public long getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(long successCount) {
        this.successCount = successCount;
    }

    public long getFailedCount() {
        return failedCount;
    }

    public void setFailedCount(long failedCount) {
        this.failedCount = failedCount;
    }

    public BigDecimal getSuccessRate() {
        return successRate;
    }

    public void setSuccessRate(BigDecimal successRate) {
        this.successRate = successRate;
    }

    public BigDecimal getAvgElapsedTime() {
        return avgElapsedTime;
    }

    public void setAvgElapsedTime(BigDecimal avgElapsedTime) {
        this.avgElapsedTime = avgElapsedTime;
    }
}
