package com.clbs.reporting.model;

/**
 * Mirrors the standard return-code levels from {@code ERRHAND.cpy}:
 * 0=SUCCESS, 4=WARNING, 8=ERROR, 12=SEVERE, 16=TERMINAL.
 */
public enum ErrorSeverity {
    SUCCESS(0),
    WARNING(4),
    ERROR(8),
    SEVERE(12),
    TERMINAL(16);

    private final int code;

    ErrorSeverity(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static ErrorSeverity fromCode(int code) {
        for (ErrorSeverity s : values()) {
            if (s.code == code) {
                return s;
            }
        }
        // Fall back to the highest severity that is <= the supplied code.
        ErrorSeverity best = SUCCESS;
        for (ErrorSeverity s : values()) {
            if (s.code <= code && s.code >= best.code) {
                best = s;
            }
        }
        return best;
    }
}
