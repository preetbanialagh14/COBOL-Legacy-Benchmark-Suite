package com.portfolio.model.enums;

/**
 * Common interface implemented by every enum that was derived from a COBOL
 * 88-level condition.  Every enum stores the original COBOL code value so the
 * modernized system remains wire-compatible with legacy VSAM/DB2 data.
 */
public interface CobolCoded {
    String getCode();
}
