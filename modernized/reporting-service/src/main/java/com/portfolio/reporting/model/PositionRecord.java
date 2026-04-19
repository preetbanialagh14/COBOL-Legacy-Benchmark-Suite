package com.portfolio.reporting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Translated from COBOL copybook POSREC.cpy.
 * Composite primary key (portfolioId, positionDate, investmentId).
 * Maps to DB2 table INVESTMENT_POSITIONS.
 */
@Entity
@Table(name = "INVESTMENT_POSITIONS")
public class PositionRecord {

    @EmbeddedId
    private PositionKey id;

    @Column(name = "QUANTITY", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantity;

    @Column(name = "COST_BASIS", nullable = false, precision = 18, scale = 2)
    private BigDecimal costBasis;

    @Column(name = "MARKET_VALUE", nullable = false, precision = 18, scale = 2)
    private BigDecimal marketValue;

    @Column(name = "CURRENCY_CODE", nullable = false, length = 3)
    private String currency;

    @Column(name = "STATUS", length = 1)
    private String status;

    @Column(name = "LAST_MAINT_DATE", nullable = false)
    private LocalDateTime lastMaintDate;

    @Column(name = "LAST_MAINT_USER", nullable = false, length = 8)
    private String lastMaintUser;

    public PositionRecord() {}

    public PositionKey getId() { return id; }
    public void setId(PositionKey id) { this.id = id; }

    public String getPortfolioId() { return id == null ? null : id.getPortfolioId(); }
    public LocalDate getPositionDate() { return id == null ? null : id.getPositionDate(); }
    public String getInvestmentId() { return id == null ? null : id.getInvestmentId(); }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public BigDecimal getCostBasis() { return costBasis; }
    public void setCostBasis(BigDecimal costBasis) { this.costBasis = costBasis; }

    public BigDecimal getMarketValue() { return marketValue; }
    public void setMarketValue(BigDecimal marketValue) { this.marketValue = marketValue; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getLastMaintDate() { return lastMaintDate; }
    public void setLastMaintDate(LocalDateTime lastMaintDate) { this.lastMaintDate = lastMaintDate; }

    public String getLastMaintUser() { return lastMaintUser; }
    public void setLastMaintUser(String lastMaintUser) { this.lastMaintUser = lastMaintUser; }

    @Embeddable
    public static class PositionKey implements Serializable {
        @Column(name = "PORTFOLIO_ID", length = 8, nullable = false)
        private String portfolioId;

        @Column(name = "POSITION_DATE", nullable = false)
        private LocalDate positionDate;

        @Column(name = "INVESTMENT_ID", length = 10, nullable = false)
        private String investmentId;

        public PositionKey() {}

        public PositionKey(String portfolioId, LocalDate positionDate, String investmentId) {
            this.portfolioId = portfolioId;
            this.positionDate = positionDate;
            this.investmentId = investmentId;
        }

        public String getPortfolioId() { return portfolioId; }
        public void setPortfolioId(String portfolioId) { this.portfolioId = portfolioId; }

        public LocalDate getPositionDate() { return positionDate; }
        public void setPositionDate(LocalDate positionDate) { this.positionDate = positionDate; }

        public String getInvestmentId() { return investmentId; }
        public void setInvestmentId(String investmentId) { this.investmentId = investmentId; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof PositionKey that)) return false;
            return Objects.equals(portfolioId, that.portfolioId)
                    && Objects.equals(positionDate, that.positionDate)
                    && Objects.equals(investmentId, that.investmentId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(portfolioId, positionDate, investmentId);
        }
    }
}
