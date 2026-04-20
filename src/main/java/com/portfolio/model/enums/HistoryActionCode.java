package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/common/HISTREC.cpy
 * Original 88-level: HIST-ACTION-CODE.
 */
public enum HistoryActionCode {
    ADD("A"),
    CHANGE("C"),
    DELETE("D");

    private final String code;

    HistoryActionCode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static HistoryActionCode fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown HistoryActionCode code: " + code));
    }
}
