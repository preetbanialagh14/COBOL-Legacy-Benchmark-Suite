package com.portfolio.reporting.dto;

import java.time.LocalDate;

/**
 * Statistics report - replaces the output of RPTSTA00.cbl.
 */
public class StatisticsReportDTO {

    private LocalDate reportDate;
    private Db2MetricsDTO db2Metrics = new Db2MetricsDTO();
    private BatchMetricsDTO batchMetrics = new BatchMetricsDTO();

    public StatisticsReportDTO() {
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    public Db2MetricsDTO getDb2Metrics() {
        return db2Metrics;
    }

    public void setDb2Metrics(Db2MetricsDTO db2Metrics) {
        this.db2Metrics = db2Metrics;
    }

    public BatchMetricsDTO getBatchMetrics() {
        return batchMetrics;
    }

    public void setBatchMetrics(BatchMetricsDTO batchMetrics) {
        this.batchMetrics = batchMetrics;
    }
}
