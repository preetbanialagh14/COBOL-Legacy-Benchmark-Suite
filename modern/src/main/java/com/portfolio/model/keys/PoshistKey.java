package com.portfolio.model.keys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/** Composite key for the {@code POSHIST} table. */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PoshistKey implements Serializable {
    @Column(name = "ACCOUNT_NO", length = 8, nullable = false)
    private String accountNo;

    @Column(name = "PORTFOLIO_ID", length = 10, nullable = false)
    private String portfolioId;

    @Column(name = "TRANS_DATE", nullable = false)
    private LocalDate transDate;

    @Column(name = "TRANS_TIME", nullable = false)
    private LocalTime transTime;
}
