package com.clbs.reporting.exception;

import com.clbs.reporting.model.ErrorCategory;
import com.clbs.reporting.model.ErrorSeverity;

import java.time.Instant;

/** JSON-serialised error envelope exposed by {@link ReportingExceptionHandler}. */
public record ErrorResponse(
        Instant timestamp,
        String program,
        ErrorCategory category,
        String code,
        ErrorSeverity severity,
        int severityCode,
        String message,
        String details) {
}
