package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/online/DB2REQ.cpy
 * Original 88-level: DB2-REQUEST-TYPE.
 */
public enum Db2RequestType {
    CONNECT("C"),
    DISCONNECT("D"),
    STATUS("S");

    private final String code;

    Db2RequestType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static Db2RequestType fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown Db2RequestType code: " + code));
    }
}
