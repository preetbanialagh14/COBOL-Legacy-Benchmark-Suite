package com.portfolio.model.keys;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Composite key for {@code PORTFOLIO_MASTER}.
 *
 * <p>The underlying VSAM PORT-KEY is 12 bytes (PORT-ID + PORT-ACCOUNT-NO), but
 * the DB2 table uses only {@code PORTFOLIO_ID} as the primary key. This class
 * wraps that single-column key so the entity can evolve toward a composite key
 * without breaking callers.
 */
@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PortfolioMasterKey implements Serializable {
    @Column(name = "PORTFOLIO_ID", length = 8, nullable = false)
    private String portfolioId;
}
