package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Derived from 88-level conditions in {@code src/copybook/common/POSREC.cpy}
 * (POS-STATUS-ACTIVE / POS-STATUS-CLOSED / POS-STATUS-PEND).
 */
public enum PositionStatus implements CobolCoded {
    ACTIVE("A"),
    CLOSED("C"),
    PENDING("P");

    private final String code;

    PositionStatus(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static PositionStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (PositionStatus value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown PositionStatus code: '" + code + "'");
    }
}
