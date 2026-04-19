package com.portfolio.reporting.dto;

import java.math.BigDecimal;

public class Db2MetricsDTO {

    private long totalCalls;
    private BigDecimal avgResponseTime = BigDecimal.ZERO;
    private BigDecimal totalCpuTime = BigDecimal.ZERO;
    private BigDecimal totalWaitTime = BigDecimal.ZERO;
    private BigDecimal totalElapsedTime = BigDecimal.ZERO;

    public Db2MetricsDTO() {
    }

    public long getTotalCalls() {
        return totalCalls;
    }

    public void setTotalCalls(long totalCalls) {
        this.totalCalls = totalCalls;
    }

    public BigDecimal getAvgResponseTime() {
        return avgResponseTime;
    }

    public void setAvgResponseTime(BigDecimal avgResponseTime) {
        this.avgResponseTime = avgResponseTime;
    }

    public BigDecimal getTotalCpuTime() {
        return totalCpuTime;
    }

    public void setTotalCpuTime(BigDecimal totalCpuTime) {
        this.totalCpuTime = totalCpuTime;
    }

    public BigDecimal getTotalWaitTime() {
        return totalWaitTime;
    }

    public void setTotalWaitTime(BigDecimal totalWaitTime) {
        this.totalWaitTime = totalWaitTime;
    }

    public BigDecimal getTotalElapsedTime() {
        return totalElapsedTime;
    }

    public void setTotalElapsedTime(BigDecimal totalElapsedTime) {
        this.totalElapsedTime = totalElapsedTime;
    }
}
