package com.portfolio.model.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Derived from 88-level conditions in {@code src/copybook/common/PORTFLIO.cpy}
 * (PORT-ACTIVE / PORT-CLOSED / PORT-SUSPENDED).
 */
public enum PortfolioStatus implements CobolCoded {
    ACTIVE("A"),
    CLOSED("C"),
    SUSPENDED("S");

    private final String code;

    PortfolioStatus(String code) {
        this.code = code;
    }

    @JsonValue
    @Override
    public String getCode() {
        return code;
    }

    public static PortfolioStatus fromCode(String code) {
        if (code == null) {
            return null;
        }
        for (PortfolioStatus value : values()) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        throw new IllegalArgumentException("Unknown PortfolioStatus code: '" + code + "'");
    }
}
