package com.portfolio.model.keys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Composite key for the {@code ERRLOG} table. */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorLogKey implements Serializable {
    @Column(name = "ERROR_TIMESTAMP", nullable = false)
    private LocalDateTime errorTimestamp;

    @Column(name = "PROGRAM_ID", length = 8, nullable = false)
    private String programId;
}
