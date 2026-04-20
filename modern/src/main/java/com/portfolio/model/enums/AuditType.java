package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code AUDITLOG.cpy} AUD-TRANSACTION / AUD-USER-ACTION / AUD-SYSTEM-EVENT. */
public enum AuditType implements CobolCoded {
    TRANSACTION("TRAN"),
    USER_ACTION("USER"),
    SYSTEM_EVENT("SYST");

    private final String code;

    AuditType(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static AuditType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (AuditType value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown AuditType code: '" + code + "'");
    }
}
