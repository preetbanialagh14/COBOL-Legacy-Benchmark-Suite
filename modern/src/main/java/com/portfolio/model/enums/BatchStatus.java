package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Derived from {@code BCHCTL.cpy} BCT-STATUS-* and {@code BCHCON.cpy} BCT-STAT-*.
 */
public enum BatchStatus implements CobolCoded {
    READY("R"),
    ACTIVE("A"),
    WAITING("W"),
    DONE("D"),
    ERROR("E");

    private final String code;

    BatchStatus(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static BatchStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (BatchStatus value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown BatchStatus code: '" + code + "'");
    }
}
