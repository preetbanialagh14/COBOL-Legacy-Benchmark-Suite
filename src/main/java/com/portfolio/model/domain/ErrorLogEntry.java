package com.portfolio.model.domain;

import com.portfolio.model.enums.ErrorLogSeverity;
import com.portfolio.model.enums.ErrorLogType;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Modernized from COBOL copybook: src/copybook/db2/DBTBLS.cpy (ERRLOG-RECORD).
 * Original: DB2 error log table row.
 */
public record ErrorLogEntry(
        Instant errorTimestamp,
        String programId,
        ErrorLogType errorType,
        ErrorLogSeverity severity,
        String errorCode,
        String errorMessage,
        LocalDate processDate,
        LocalTime processTime,
        String userId,
        String additionalInfo) {
}
