package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Derived from {@code AUDITLOG.cpy}. Each code is an 8-character padded value,
 * preserving the exact COBOL X(8) width used in the legacy record.
 */
public enum AuditAction implements CobolCoded {
    CREATE("CREATE  "),
    UPDATE("UPDATE  "),
    DELETE("DELETE  "),
    INQUIRE("INQUIRE "),
    LOGIN("LOGIN   "),
    LOGOUT("LOGOUT  "),
    STARTUP("STARTUP "),
    SHUTDOWN("SHUTDOWN");

    private final String code;

    AuditAction(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static AuditAction fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (AuditAction value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown AuditAction code: '" + code + "'");
    }
}
