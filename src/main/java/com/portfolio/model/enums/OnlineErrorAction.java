package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/online/ERRHND.cpy
 * Original 88-level: ERR-ACTION.
 */
public enum OnlineErrorAction {
    RETURN("R"),
    CONTINUE("C"),
    ABEND("A");

    private final String code;

    OnlineErrorAction(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static OnlineErrorAction fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown OnlineErrorAction code: " + code));
    }
}
