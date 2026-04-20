package com.portfolio.model.keys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/** Composite key for {@code INVESTMENT_POSITIONS}. */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentPositionKey implements Serializable {
    @Column(name = "PORTFOLIO_ID", length = 8, nullable = false)
    private String portfolioId;

    @Column(name = "INVESTMENT_ID", length = 10, nullable = false)
    private String investmentId;

    @Column(name = "POSITION_DATE", nullable = false)
    private LocalDate positionDate;
}
