package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code RETHND.cpy} ACTION-CONTINUE / ACTION-ABORT / ACTION-RETRY. */
public enum ReturnAction implements CobolCoded {
    CONTINUE("C"),
    ABORT("A"),
    RETRY("R");

    private final String code;

    ReturnAction(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static ReturnAction fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ReturnAction value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown ReturnAction code: '" + code + "'");
    }
}
