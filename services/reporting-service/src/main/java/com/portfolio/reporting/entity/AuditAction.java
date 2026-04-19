package com.portfolio.reporting.entity;

/**
 * AUD-ACTION values from AUDITLOG.cpy. Codes are padded to 8 characters to
 * match the COBOL PIC X(8) field.
 */
public enum AuditAction {
    CREATE("CREATE"),
    UPDATE("UPDATE"),
    DELETE("DELETE"),
    INQUIRE("INQUIRE"),
    LOGIN("LOGIN"),
    LOGOUT("LOGOUT"),
    STARTUP("STARTUP"),
    SHUTDOWN("SHUTDOWN");

    private final String code;

    AuditAction(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static AuditAction fromCode(String code) {
        if (code == null) {
            return null;
        }
        String trimmed = code.trim();
        for (AuditAction a : values()) {
            if (a.code.equals(trimmed)) {
                return a;
            }
        }
        throw new IllegalArgumentException("Unknown audit action code: '" + code + "'");
    }
}
