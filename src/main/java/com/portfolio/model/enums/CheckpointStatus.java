package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/batch/CKPRST.cpy
 * Original 88-level: CK-STATUS.
 */
public enum CheckpointStatus {
    INITIAL("I"),
    ACTIVE("A"),
    COMPLETE("C"),
    FAILED("F"),
    RESTARTED("R");

    private final String code;

    CheckpointStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static CheckpointStatus fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown CheckpointStatus code: " + code));
    }
}
