package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/batch/BCHCTL.cpy
 * Original 88-level: BCT-STATUS.
 */
public enum BatchStatus {
    READY("R"),
    ACTIVE("A"),
    WAITING("W"),
    DONE("D"),
    ERROR("E");

    private final String code;

    BatchStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static BatchStatus fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown BatchStatus code: " + code));
    }
}
