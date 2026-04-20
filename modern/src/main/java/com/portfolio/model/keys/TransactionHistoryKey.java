package com.portfolio.model.keys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/** Key wrapper for {@code TRANSACTION_HISTORY} (single-column {@code TRANSACTION_ID}). */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionHistoryKey implements Serializable {
    /** TRANSACTION_ID CHAR(20) — format: YYYYMMDDHHMMSS + 6-digit sequence. */
    @Column(name = "TRANSACTION_ID", length = 20, nullable = false)
    private String transactionId;
}
