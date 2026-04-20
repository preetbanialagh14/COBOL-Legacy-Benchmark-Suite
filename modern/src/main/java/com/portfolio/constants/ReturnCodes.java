package com.portfolio.constants;

/**
 * Standard batch return code thresholds from
 * {@code src/copybook/common/COMMON.cpy} (RC-*) and
 * {@code src/copybook/common/ERRHAND.cpy} (ERR-RETURN-CODES).
 */
public final class ReturnCodes {
    public static final int SUCCESS = 0;
    public static final int WARNING = 4;
    public static final int ERROR = 8;
    public static final int SEVERE = 12;
    public static final int CRITICAL = 16;

    private ReturnCodes() {
    }
}
