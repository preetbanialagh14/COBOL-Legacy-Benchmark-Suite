package com.clbs.reporting.model;

/**
 * Mirrors the {@code AUD-TYPE} 88-level values from {@code AUDITLOG.cpy}:
 * TRAN, USER, SYST.
 */
public enum AuditType {
    TRANSACTION("TRAN"),
    USER_ACTION("USER"),
    SYSTEM_EVENT("SYST");

    private final String code;

    AuditType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static AuditType fromCode(String code) {
        if (code == null) {
            return null;
        }
        String trimmed = code.trim();
        for (AuditType t : values()) {
            if (t.code.equals(trimmed)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Unknown audit type code: '" + code + "'");
    }
}
