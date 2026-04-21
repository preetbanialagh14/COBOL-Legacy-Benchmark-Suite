package com.portfolio.inquiry.dto;

import java.time.LocalDateTime;

/**
 * Error envelope matching ERRHNDL.cbl P300-FORMAT-MESSAGE output
 * (lines 92-101): "Error in {program} - {message} ({traceId})".
 */
public record ErrorResponse(
    LocalDateTime timestamp,
    int status,
    String program,
    int responseCode,
    String severity,
    String message,
    String traceId
) {
}
