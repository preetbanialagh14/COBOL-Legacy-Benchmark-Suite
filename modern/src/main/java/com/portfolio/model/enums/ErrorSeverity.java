package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from online {@code ERRHND.cpy} ERR-FATAL / WARNING / INFO. */
public enum ErrorSeverity implements CobolCoded {
    FATAL("F"),
    WARNING("W"),
    INFO("I");

    private final String code;

    ErrorSeverity(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static ErrorSeverity fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ErrorSeverity value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown ErrorSeverity code: '" + code + "'");
    }
}
