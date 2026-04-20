package com.portfolio.model.common;

/**
 * Modernized from COBOL copybook: src/copybook/common/COMMON.cpy
 * Original: STATUS-CODES (single-character record status literals).
 *
 * <p>Prefer the type-safe enums ({@link com.portfolio.model.enums.PortfolioStatus},
 * {@link com.portfolio.model.enums.PositionStatus},
 * {@link com.portfolio.model.enums.TransactionStatus}) over these string constants
 * when the containing record has a dedicated status enum.
 */
public final class StatusCode {

    public static final String ACTIVE = "A";
    public static final String CLOSED = "C";
    public static final String PENDING = "P";
    public static final String SUSPENDED = "S";
    public static final String FAILED = "F";
    public static final String REVERSED = "R";

    private StatusCode() {
    }
}
