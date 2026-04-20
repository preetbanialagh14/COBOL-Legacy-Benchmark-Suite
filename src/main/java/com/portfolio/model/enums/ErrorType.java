package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/common/RETHND.cpy
 * Original 88-level: ERROR-TYPE.
 */
public enum ErrorType {
    VALIDATION("V"),
    PROCESSING("P"),
    DATABASE("D"),
    FILE("F"),
    SECURITY("S");

    private final String code;

    ErrorType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ErrorType fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ErrorType code: " + code));
    }
}
