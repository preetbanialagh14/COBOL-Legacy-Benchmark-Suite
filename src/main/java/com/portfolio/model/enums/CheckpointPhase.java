package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/batch/CKPRST.cpy
 * Original 88-level: CK-PHASE (2-character numeric phase indicator).
 */
public enum CheckpointPhase {
    INIT("00"),
    READ("10"),
    PROC("20"),
    UPDT("30"),
    TERM("40");

    private final String code;

    CheckpointPhase(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static CheckpointPhase fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown CheckpointPhase code: " + code));
    }
}
