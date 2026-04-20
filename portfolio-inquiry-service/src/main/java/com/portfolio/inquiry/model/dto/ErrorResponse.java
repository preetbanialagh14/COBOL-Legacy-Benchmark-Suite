package com.portfolio.inquiry.model.dto;

import java.time.OffsetDateTime;

/**
 * Replaces both the {@code ERRMAP} BMS screen (see {@code INQSET.bms}
 * lines 89-99) and the {@code ERRHND.cpy} structure (severity, message,
 * action, trace id) used throughout the legacy inquiry programs.
 */
public record ErrorResponse(
        OffsetDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        String traceId
) {
}
