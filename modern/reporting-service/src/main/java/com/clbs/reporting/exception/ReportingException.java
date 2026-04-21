package com.clbs.reporting.exception;

import com.clbs.reporting.model.ErrorCategory;
import com.clbs.reporting.model.ErrorSeverity;

/**
 * Application-level exception that preserves the COBOL error structure from
 * {@code ERRHAND.cpy} / {@code ERRPROC.cbl}: program, category, code, severity,
 * text, and optional details.
 */
public class ReportingException extends RuntimeException {

    private final String program;
    private final ErrorCategory category;
    private final String errorCode;
    private final ErrorSeverity severity;
    private final String details;

    public ReportingException(String program, ErrorCategory category, String errorCode,
                              ErrorSeverity severity, String message, String details) {
        super(message);
        this.program = program;
        this.category = category;
        this.errorCode = errorCode;
        this.severity = severity;
        this.details = details;
    }

    public ReportingException(String program, ErrorCategory category, String errorCode,
                              ErrorSeverity severity, String message) {
        this(program, category, errorCode, severity, message, null);
    }

    public String getProgram() {
        return program;
    }

    public ErrorCategory getCategory() {
        return category;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public ErrorSeverity getSeverity() {
        return severity;
    }

    public String getDetails() {
        return details;
    }
}
