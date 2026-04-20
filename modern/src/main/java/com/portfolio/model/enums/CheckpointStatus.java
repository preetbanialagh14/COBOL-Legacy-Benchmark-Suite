package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code CKPRST.cpy} CK-INITIAL / ACTIVE / COMPLETE / FAILED / RESTARTED. */
public enum CheckpointStatus implements CobolCoded {
    INITIAL("I"),
    ACTIVE("A"),
    COMPLETE("C"),
    FAILED("F"),
    RESTARTED("R");

    private final String code;

    CheckpointStatus(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static CheckpointStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (CheckpointStatus value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown CheckpointStatus code: '" + code + "'");
    }
}
