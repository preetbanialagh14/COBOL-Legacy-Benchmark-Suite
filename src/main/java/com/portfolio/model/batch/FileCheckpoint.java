package com.portfolio.model.batch;

/**
 * Modernized from COBOL copybook: src/copybook/batch/CKPRST.cpy
 * Original: CK-FILE-STATUS OCCURS entry.
 */
public record FileCheckpoint(
        String fileName,
        String filePosition,
        String fileStatus) {
}
