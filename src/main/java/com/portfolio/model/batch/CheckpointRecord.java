package com.portfolio.model.batch;

import java.time.LocalDate;

/**
 * Modernized from COBOL copybook: src/copybook/batch/CKPRST.cpy
 * Original: CHECKPOINT-RECORD (VSAM KSDS checkpoint row).
 *
 * <p>{@code data} is the opaque 400-byte {@code CKR-DATA} blob from the legacy record.
 */
public record CheckpointRecord(
        String programId,
        LocalDate runDate,
        byte[] data) {

    public CheckpointRecord {
        data = data == null ? new byte[0] : data.clone();
    }

    @Override
    public byte[] data() {
        return data.clone();
    }
}
