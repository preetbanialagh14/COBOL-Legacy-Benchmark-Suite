package com.clbs.reporting.model;

/**
 * Mirrors the {@code POS-STATUS} 88-level values from {@code POSREC.cpy}.
 * Persisted as the single-character COBOL code so reports remain byte-compatible.
 */
public enum PositionStatus {
    ACTIVE("A"),
    CLOSED("C"),
    PENDING("P");

    private final String code;

    PositionStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static PositionStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        String trimmed = code.trim();
        for (PositionStatus s : values()) {
            if (s.code.equals(trimmed)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown position status code: '" + code + "'");
    }
}
