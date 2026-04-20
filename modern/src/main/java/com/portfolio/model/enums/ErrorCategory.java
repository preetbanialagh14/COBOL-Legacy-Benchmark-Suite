package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Derived from {@code ERRHAND.cpy} ERR-CAT-VSAM / ERR-CAT-VALID / ERR-CAT-PROC / ERR-CAT-SYSTEM.
 */
public enum ErrorCategory implements CobolCoded {
    VSAM("VS"),
    VALIDATION("VL"),
    PROCESSING("PR"),
    SYSTEM("SY");

    private final String code;

    ErrorCategory(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static ErrorCategory fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ErrorCategory value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown ErrorCategory code: '" + code + "'");
    }
}
