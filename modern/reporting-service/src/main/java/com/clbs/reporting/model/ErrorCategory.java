package com.clbs.reporting.model;

/**
 * Mirrors the {@code ERR-CATEGORIES} codes from {@code ERRHAND.cpy}:
 * VS=VSAM, VL=Validation, PR=Processing, SY=System.
 */
public enum ErrorCategory {
    VSAM("VS"),
    VALIDATION("VL"),
    PROCESSING("PR"),
    SYSTEM("SY");

    private final String code;

    ErrorCategory(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ErrorCategory fromCode(String code) {
        if (code == null) {
            return null;
        }
        String trimmed = code.trim();
        for (ErrorCategory c : values()) {
            if (c.code.equals(trimmed)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Unknown error category code: '" + code + "'");
    }
}
