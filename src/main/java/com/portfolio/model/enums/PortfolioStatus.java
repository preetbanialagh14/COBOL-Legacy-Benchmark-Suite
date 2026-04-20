package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/common/PORTFLIO.cpy
 * Original 88-level: PORT-STATUS.
 */
public enum PortfolioStatus {
    ACTIVE("A"),
    CLOSED("C"),
    SUSPENDED("S");

    private final String code;

    PortfolioStatus(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static PortfolioStatus fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown PortfolioStatus code: " + code));
    }
}
