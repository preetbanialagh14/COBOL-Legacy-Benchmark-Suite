package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/db2/DBTBLS.cpy
 * Original 88-level: EL-ERROR-TYPE.
 */
public enum ErrorLogType {
    SYSTEM("S"),
    APPLICATION("A"),
    DATA("D");

    private final String code;

    ErrorLogType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ErrorLogType fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ErrorLogType code: " + code));
    }
}
