package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/common/ERRHAND.cpy
 * Original: ERR-CATEGORIES.
 */
public enum ErrorCategory {
    VSAM("VS"),
    VALIDATION("VL"),
    PROCESSING("PR"),
    SYSTEM("SY");

    private final String code;

    ErrorCategory(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ErrorCategory fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ErrorCategory code: " + code));
    }
}
