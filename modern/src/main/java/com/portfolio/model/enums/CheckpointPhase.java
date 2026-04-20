package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code CKPRST.cpy} CK-PHASE-INIT / READ / PROC / UPDT / TERM. */
public enum CheckpointPhase implements CobolCoded {
    INIT("00"),
    READ("10"),
    PROCESS("20"),
    UPDATE("30"),
    TERMINATE("40");

    private final String code;

    CheckpointPhase(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static CheckpointPhase fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (CheckpointPhase value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown CheckpointPhase code: '" + code + "'");
    }
}
