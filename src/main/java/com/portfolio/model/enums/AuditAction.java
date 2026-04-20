package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/common/AUDITLOG.cpy
 * Original 88-level: AUD-ACTION (COBOL values are space-padded to 8 chars; codes here are trimmed).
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
        String trimmed = code == null ? null : code.trim();
        return Arrays.stream(values())
                .filter(t -> t.code.equals(trimmed))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown AuditAction code: " + code));
    }
}
