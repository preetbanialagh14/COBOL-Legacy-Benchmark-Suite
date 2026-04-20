package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code RETHND.cpy} ERR-VALIDATION / ERR-PROCESSING / ERR-DATABASE / ERR-FILE / ERR-SECURITY. */
public enum ErrorType implements CobolCoded {
    VALIDATION("V"),
    PROCESSING("P"),
    DATABASE("D"),
    FILE("F"),
    SECURITY("S");

    private final String code;

    ErrorType(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static ErrorType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ErrorType value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown ErrorType code: '" + code + "'");
    }
}
