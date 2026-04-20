package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/online/ERRHND.cpy
 * Original 88-level: ERR-SEVERITY.
 */
public enum OnlineErrorSeverity {
    FATAL("F"),
    WARNING("W"),
    INFO("I");

    private final String code;

    OnlineErrorSeverity(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static OnlineErrorSeverity fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown OnlineErrorSeverity code: " + code));
    }
}
