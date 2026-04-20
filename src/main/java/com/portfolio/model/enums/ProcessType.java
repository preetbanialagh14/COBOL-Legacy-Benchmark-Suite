package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/batch/BCHCON.cpy
 * Original: BCT-PROC-TYPES.
 */
public enum ProcessType {
    INITIAL("INI"),
    UPDATE("UPD"),
    REPORT("RPT"),
    CLEANUP("CLN");

    private final String code;

    ProcessType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ProcessType fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ProcessType code: " + code));
    }
}
