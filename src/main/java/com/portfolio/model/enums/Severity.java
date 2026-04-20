package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/common/ERRHAND.cpy
 * Original: ERR-RETURN-CODES (numeric severity levels).
 */
public enum Severity {
    SUCCESS(0),
    WARNING(4),
    ERROR(8),
    SEVERE(12),
    TERMINAL(16);

    private final int code;

    Severity(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static Severity fromCode(int code) {
        return Arrays.stream(values())
                .filter(t -> t.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown Severity code: " + code));
    }
}
