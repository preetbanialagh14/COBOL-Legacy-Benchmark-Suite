package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from online {@code ERRHND.cpy} ERR-RETURN / CONTINUE / ABEND. */
public enum ErrorAction implements CobolCoded {
    RETURN("R"),
    CONTINUE("C"),
    ABEND("A");

    private final String code;

    ErrorAction(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static ErrorAction fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ErrorAction value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown ErrorAction code: '" + code + "'");
    }
}
