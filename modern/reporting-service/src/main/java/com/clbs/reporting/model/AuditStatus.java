package com.clbs.reporting.model;

/**
 * Mirrors the {@code AUD-STATUS} 88-level values from {@code AUDITLOG.cpy}:
 * SUCC, FAIL, WARN.
 */
public enum AuditStatus {
    SUCCESS("SUCC"),
    FAILURE("FAIL"),
    WARNING("WARN");

    private final String code;

    AuditStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static AuditStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        String trimmed = code.trim();
        for (AuditStatus s : values()) {
            if (s.code.equals(trimmed)) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown audit status code: '" + code + "'");
    }
}
