package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/common/RTNCODE.cpy
 * Original 88-level: RC-STATUS.
 */
public enum ReturnCodeStatus {
    SUCCESS("S"),
    WARNING("W"),
    ERROR("E"),
    SEVERE("F");

    private final String code;

    ReturnCodeStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ReturnCodeStatus fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ReturnCodeStatus code: " + code));
    }
}
