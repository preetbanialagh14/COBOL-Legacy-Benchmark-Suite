package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/db2/DBTBLS.cpy
 * Original 88-level: EL-ERROR-SEVERITY.
 */
public enum ErrorLogSeverity {
    INFO(1),
    WARN(2),
    ERROR(3),
    SEVERE(4);

    private final int code;

    ErrorLogSeverity(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static ErrorLogSeverity fromCode(int code) {
        return Arrays.stream(values())
                .filter(t -> t.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ErrorLogSeverity code: " + code));
    }
}
