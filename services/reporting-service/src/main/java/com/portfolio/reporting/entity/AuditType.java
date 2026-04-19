package com.portfolio.reporting.entity;

/**
 * AUD-TYPE values from AUDITLOG.cpy.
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
