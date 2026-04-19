package com.portfolio.reporting.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class AuditSummaryDTO {

    private long totalEntries;
    private Map<String, Long> countsByType = new LinkedHashMap<>();
    private Map<String, Long> countsByAction = new LinkedHashMap<>();
    private Map<String, Long> countsByStatus = new LinkedHashMap<>();

    public AuditSummaryDTO() {
    }

    public long getTotalEntries() {
        return totalEntries;
    }

    public void setTotalEntries(long totalEntries) {
        this.totalEntries = totalEntries;
    }

    public Map<String, Long> getCountsByType() {
        return countsByType;
    }

    public void setCountsByType(Map<String, Long> countsByType) {
        this.countsByType = countsByType;
    }

    public Map<String, Long> getCountsByAction() {
        return countsByAction;
    }

    public void setCountsByAction(Map<String, Long> countsByAction) {
        this.countsByAction = countsByAction;
    }

    public Map<String, Long> getCountsByStatus() {
        return countsByStatus;
    }

    public void setCountsByStatus(Map<String, Long> countsByStatus) {
        this.countsByStatus = countsByStatus;
    }
}
