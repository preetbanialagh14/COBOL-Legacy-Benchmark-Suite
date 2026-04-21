package com.clbs.reporting.model;

/**
 * Mirrors the {@code AUD-ACTION} 88-level values from {@code AUDITLOG.cpy}.
 * COBOL stores the value right-padded to 8 characters; the stored code here is
 * the un-padded token.
 */
public enum AuditAction {
    CREATE,
    UPDATE,
    DELETE,
    INQUIRE,
    LOGIN,
    LOGOUT,
    STARTUP,
    SHUTDOWN;

    public String getCode() {
        return name();
    }

    public static AuditAction fromCode(String code) {
        if (code == null) {
            return null;
        }
        return valueOf(code.trim().toUpperCase());
    }
}
