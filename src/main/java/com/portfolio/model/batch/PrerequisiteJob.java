package com.portfolio.model.batch;

/**
 * Modernized from COBOL copybook: src/copybook/batch/BCHCTL.cpy
 * Original: BCT-PREREQ-JOBS OCCURS entry.
 */
public record PrerequisiteJob(
        String jobName,
        int sequenceNumber,
        int requiredReturnCode) {
}
