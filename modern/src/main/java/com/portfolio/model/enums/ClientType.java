package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Derived from 88-level conditions in {@code src/copybook/common/PORTFLIO.cpy}
 * (PORT-INDIVIDUAL / PORT-CORPORATE / PORT-TRUST).
 */
public enum ClientType implements CobolCoded {
    INDIVIDUAL("I"),
    CORPORATE("C"),
    TRUST("T");

    private final String code;

    ClientType(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static ClientType fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (ClientType value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown ClientType code: '" + code + "'");
    }
}
