package com.clbs.reporting.model;

/**
 * Mirrors the {@code BCT-STATUS} 88-level values from {@code BCHCTL.cpy}:
 * R=Ready, A=Active, W=Waiting, D=Done, E=Error.
 */
public enum BatchStatus {
    READY("R"),
    ACTIVE("A"),
    WAITING("W"),
    DONE("D"),
    ERROR("E");

    private final String code;

    BatchStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static BatchStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        String trimmed = code.trim();
        for (BatchStatus s : values()) {
            if (s.code.equals(trimmed)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown batch status code: '" + code + "'");
    }
}
