package com.portfolio.reporting.dto;

import java.util.LinkedHashMap;
import java.util.Map;

public class ErrorSummaryDTO {

    private long totalErrors;
    private Map<Integer, Long> countsBySeverity = new LinkedHashMap<>();
    private Map<String, Long> countsByProgram = new LinkedHashMap<>();

    public ErrorSummaryDTO() {
    }

    public long getTotalErrors() {
        return totalErrors;
    }

    public void setTotalErrors(long totalErrors) {
        this.totalErrors = totalErrors;
    }

    public Map<Integer, Long> getCountsBySeverity() {
        return countsBySeverity;
    }

    public void setCountsBySeverity(Map<Integer, Long> countsBySeverity) {
        this.countsBySeverity = countsBySeverity;
    }

    public Map<String, Long> getCountsByProgram() {
        return countsByProgram;
    }

    public void setCountsByProgram(Map<String, Long> countsByProgram) {
        this.countsByProgram = countsByProgram;
    }
}
