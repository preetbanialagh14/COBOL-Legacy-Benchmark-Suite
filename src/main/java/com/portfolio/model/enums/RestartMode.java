package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/batch/CKPRST.cpy
 * Original 88-level: CK-RESTART-MODE.
 */
public enum RestartMode {
    NORMAL("N"),
    RESTART("R"),
    RECOVER("C");

    private final String code;

    RestartMode(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static RestartMode fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown RestartMode code: " + code));
    }
}
