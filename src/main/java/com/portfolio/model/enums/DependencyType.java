package com.portfolio.model.enums;

import java.util.Arrays;

/**
 * Modernized from COBOL copybook: src/copybook/batch/BCHCON.cpy
 * Original: BCT-DEP-TYPES.
 */
public enum DependencyType {
    REQUIRED("R"),
    OPTIONAL("O"),
    EXCLUSIVE("X");

    private final String code;

    DependencyType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static DependencyType fromCode(String code) {
        return Arrays.stream(values())
                .filter(t -> t.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown DependencyType code: " + code));
    }
}
