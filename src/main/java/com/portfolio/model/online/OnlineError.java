package com.portfolio.model.online;

import com.portfolio.model.enums.OnlineErrorAction;
import com.portfolio.model.enums.OnlineErrorSeverity;

import java.time.Instant;

/**
 * Modernized from COBOL copybook: src/copybook/online/ERRHND.cpy
 * Original: ERROR-HANDLING (online / CICS error envelope).
 */
public record OnlineError(
        String program,
        String paragraph,
        int sqlCode,
        int cicsResponse,
        int cicsResponse2,
        OnlineErrorSeverity severity,
        String message,
        OnlineErrorAction action,
        String traceId,
        Instant timestamp) {
}
