package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/common/PORTFLIO.cpy
 * Original 88-level: PORT-CLIENT-TYPE.
 */
public enum ClientType {
    INDIVIDUAL("I"),
    CORPORATE("C"),
    TRUST("T");

    private final String code;

    ClientType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static ClientType fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown ClientType code: " + code));
    }
}
