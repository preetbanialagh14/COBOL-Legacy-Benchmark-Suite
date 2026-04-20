package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/batch/PRCSEQ.cpy
 * Original 88-level: PSR-FREQ.
 */
public enum ProcessFrequency {
    DAILY("D"),
    WEEKLY("W"),
    MONTHLY("M");

    private final String code;

    ProcessFrequency(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ProcessFrequency fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ProcessFrequency code: " + code));
    }
}
