package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Derived from {@code RTNCODE.cpy}
 * RC-STATUS-SUCCESS / RC-STATUS-WARNING / RC-STATUS-ERROR / RC-STATUS-SEVERE.
 */
public enum ReturnCodeStatus implements CobolCoded {
    SUCCESS("S"),
    WARNING("W"),
    ERROR("E"),
    SEVERE("F");

    private final String code;

    ReturnCodeStatus(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static ReturnCodeStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ReturnCodeStatus value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown ReturnCodeStatus code: '" + code + "'");
    }
}
