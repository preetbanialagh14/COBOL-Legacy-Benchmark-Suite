package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code AUDITLOG.cpy} AUD-SUCCESS / AUD-FAILURE / AUD-WARNING. */
public enum AuditStatus implements CobolCoded {
    SUCCESS("SUCC"),
    FAILURE("FAIL"),
    WARNING("WARN");

    private final String code;

    AuditStatus(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static AuditStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (AuditStatus value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown AuditStatus code: '" + code + "'");
    }
}
