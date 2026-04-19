package com.portfolio.reporting.exception;

/** Thrown when report generation fails.  Maps to COBOL RC=12 (ERR-SEVERE). */
public class ReportGenerationException extends RuntimeException {
    private final int returnCode;

    public ReportGenerationException(String message) {
        this(message, 12, null);
    }

    public ReportGenerationException(String message, Throwable cause) {
        this(message, 12, cause);
    }

    public ReportGenerationException(String message, int returnCode, Throwable cause) {
        super(message, cause);
        this.returnCode = returnCode;
    }

    public int getReturnCode() { return returnCode; }
}
