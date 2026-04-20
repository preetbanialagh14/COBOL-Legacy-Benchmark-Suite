package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code DB2REQ.cpy} DB2-CONNECT / DISCONNECT / STATUS. */
public enum Db2RequestType implements CobolCoded {
    CONNECT("C"),
    DISCONNECT("D"),
    STATUS("S");

    private final String code;

    Db2RequestType(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static Db2RequestType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (Db2RequestType value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown Db2RequestType code: '" + code + "'");
    }
}
