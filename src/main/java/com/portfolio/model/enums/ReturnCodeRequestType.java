package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/common/RTNCODE.cpy
 * Original 88-level: RC-REQUEST-TYPE.
 */
public enum ReturnCodeRequestType {
    INITIALIZE("I"),
    SET("S"),
    GET("G"),
    LOG("L"),
    ANALYZE("A");

    private final String code;

    ReturnCodeRequestType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ReturnCodeRequestType fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ReturnCodeRequestType code: " + code));
    }
}
