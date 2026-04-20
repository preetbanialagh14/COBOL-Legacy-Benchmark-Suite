package com.portfolio.model.error;

import com.portfolio.model.enums.ErrorCategory;
import com.portfolio.model.enums.Severity;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Modernized from COBOL copybook: src/copybook/common/ERRHAND.cpy
 * Original: ERR-MESSAGE structure.
 */
public record ErrorMessage(
        LocalDate errorDate,
        LocalTime errorTime,
        String program,
        ErrorCategory category,
        String errorCode,
        Severity severity,
        String text,
        String details) {
}
