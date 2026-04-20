package com.portfolio.model.common;

import com.portfolio.model.enums.ReturnCodeRequestType;
import com.portfolio.model.enums.ReturnCodeStatus;

import java.time.Instant;

/**
 * Modernized from COBOL copybooks: src/copybook/common/COMMON.cpy (RETURN-CODES)
 * and src/copybook/common/RTNCODE.cpy (RETURN-CODE-AREA).
 *
 * <p>Combines the static severity thresholds ({@link #SUCCESS}, {@link #WARNING},
 * etc.) with the dynamic return-code tracking record used by RTNCDE00.
 */
public record ReturnCode(
        ReturnCodeRequestType requestType,
        String programId,
        int currentCode,
        int highestCode,
        int newCode,
        ReturnCodeStatus status,
        String message,
        Instant startTime,
        Instant endTime,
        int totalCodes,
        int maxCode,
        int minCode) {

    // RETURN-CODES severity thresholds (from COMMON.cpy)
    public static final int SUCCESS = 0;
    public static final int WARNING = 4;
    public static final int ERROR = 8;
    public static final int SEVERE = 12;
    public static final int CRITICAL = 16;
}
