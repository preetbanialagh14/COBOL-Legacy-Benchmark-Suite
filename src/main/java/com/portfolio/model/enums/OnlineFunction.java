package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/online/INQCOM.cpy
 * Original 88-level: INQCOM-FUNCTION.
 */
public enum OnlineFunction {
    MENU("MENU"),
    PORTFOLIO("INQP"),
    HISTORY("INQH"),
    EXIT("EXIT");

    private final String code;

    OnlineFunction(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static OnlineFunction fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown OnlineFunction code: " + code));
    }
}
