package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/common/RETHND.cpy
 * Original 88-level: ACTION-FLAG.
 */
public enum ActionFlag {
    CONTINUE("C"),
    ABORT("A"),
    RETRY("R");

    private final String code;

    ActionFlag(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ActionFlag fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ActionFlag code: " + code));
    }
}
