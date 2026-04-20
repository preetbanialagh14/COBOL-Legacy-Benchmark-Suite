package com.portfolio.inquiry.model.entity;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Composite primary key for {@link InvestmentPosition}. Matches the
 * composite key declared on the {@code INVESTMENT_POSITIONS} table:
 * {@code (PORTFOLIO_ID, INVESTMENT_ID, POSITION_DATE)}.
 */
public class InvestmentPositionId implements Serializable {

    private String portfolioId;
    private String investmentId;
    private LocalDate positionDate;

    public InvestmentPositionId() {
    }

    public InvestmentPositionId(String portfolioId, String investmentId, LocalDate positionDate) {
        this.portfolioId = portfolioId;
        this.investmentId = investmentId;
        this.positionDate = positionDate;
    }

    public String getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(String portfolioId) {
        this.portfolioId = portfolioId;
    }

    public String getInvestmentId() {
        return investmentId;
    }

    public void setInvestmentId(String investmentId) {
        this.investmentId = investmentId;
    }

    public LocalDate getPositionDate() {
        return positionDate;
    }

    public void setPositionDate(LocalDate positionDate) {
        this.positionDate = positionDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InvestmentPositionId other)) {
            return false;
        }
        return Objects.equals(portfolioId, other.portfolioId)
                && Objects.equals(investmentId, other.investmentId)
                && Objects.equals(positionDate, other.positionDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(portfolioId, investmentId, positionDate);
    }
}
