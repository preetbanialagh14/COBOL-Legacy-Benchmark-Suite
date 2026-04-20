package com.portfolio.model.batch;

/**
 * Modernized from COBOL copybook: src/copybook/batch/PRCSEQ.cpy
 * Original: PSR-DEP-ENTRY OCCURS entry.
 *
 * <p>{@code dependencyType} uses the PSR-DEP-TYPE code: {@code 'H'} = hard,
 * {@code 'S'} = soft. {@code maxReturnCode} is the highest return code the
 * dependency may emit while still being considered satisfied.
 */
public record ProcessDependency(
        String processId,
        String dependencyType,
        int maxReturnCode) {
}
