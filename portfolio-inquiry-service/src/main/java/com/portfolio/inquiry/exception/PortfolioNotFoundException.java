package com.portfolio.inquiry.exception;

/**
 * Thrown when a portfolio identifier has no corresponding master record or
 * (in the case of positions) no holdings on file.
 *
 * <p>Replaces {@code P900-NOT-FOUND} in {@code INQPORT.cbl} (line 97:
 * "Position not found for account"), which originally set
 * {@code INQCOM-ERROR-MSG} in COMMAREA.</p>
 */
public class PortfolioNotFoundException extends RuntimeException {

    public PortfolioNotFoundException(String portfolioId) {
        super("Portfolio not found for id: " + portfolioId);
    }
}
