package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/** Derived from {@code PRCSEQ.cpy} PSR-DAILY / WEEKLY / MONTHLY. */
public enum ProcessFrequency implements CobolCoded {
    DAILY("D"),
    WEEKLY("W"),
    MONTHLY("M");

    private final String code;

    ProcessFrequency(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static ProcessFrequency fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ProcessFrequency value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown ProcessFrequency code: '" + code + "'");
    }
}
