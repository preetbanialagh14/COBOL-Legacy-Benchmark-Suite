package com.clbs.reporting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

/**
 * JPA entity for the {@code positions} table.
 *
 * <p>Translated from {@code POSREC.cpy}:
 * <ul>
 *   <li>{@code POS-QUANTITY PIC S9(11)V9(4) COMP-3} &rarr; {@code BigDecimal(15,4)}</li>
 *   <li>{@code POS-COST-BASIS PIC S9(13)V9(2) COMP-3} &rarr; {@code BigDecimal(15,2)}</li>
 *   <li>{@code POS-MARKET-VALUE PIC S9(13)V9(2) COMP-3} &rarr; {@code BigDecimal(15,2)}</li>
 * </ul>
 * COMP-3 (packed decimal) must be represented with {@link BigDecimal} &mdash; never
 * {@code double} or {@code float} &mdash; to preserve the exact precision of the legacy
 * financial calculations.
 */
@Entity
@Table(name = "positions")
@IdClass(PositionRecord.PositionKey.class)
public class PositionRecord {

    @Id
    @Column(name = "portfolio_id", length = 8, nullable = false)
    private String portfolioId;

    @Id
    @Column(name = "position_date", nullable = false)
    private LocalDate date;

    @Id
    @Column(name = "investment_id", length = 10, nullable = false)
    private String investmentId;

    @Column(name = "description", length = 30)
    private String description;

    @Column(name = "quantity", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantity;

    @Column(name = "cost_basis", precision = 15, scale = 2, nullable = false)
    private BigDecimal costBasis;

    @Column(name = "market_value", precision = 15, scale = 2, nullable = false)
    private BigDecimal marketValue;

    /**
     * Previous-day market value, used by {@code RPTPOS00} to compute daily change %.
     * Source COBOL field: {@code POS-PREVIOUS-VALUE}.
     */
    @Column(name = "previous_value", precision = 15, scale = 2)
    private BigDecimal previousValue;

    @Column(name = "currency", length = 3)
    private String currency;

    @Column(name = "status", length = 1, nullable = false)
    @Convert(converter = PositionStatusConverter.class)
    @Enumerated(EnumType.STRING)
    private PositionStatus status;

    @Column(name = "last_maint_date")
    private Instant lastMaintDate;

    @Column(name = "last_maint_user", length = 8)
    private String lastMaintUser;

    public PositionRecord() {
    }

    public String getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(String portfolioId) {
        this.portfolioId = portfolioId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getInvestmentId() {
        return investmentId;
    }

    public void setInvestmentId(String investmentId) {
        this.investmentId = investmentId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getCostBasis() {
        return costBasis;
    }

    public void setCostBasis(BigDecimal costBasis) {
        this.costBasis = costBasis;
    }

    public BigDecimal getMarketValue() {
        return marketValue;
    }

    public void setMarketValue(BigDecimal marketValue) {
        this.marketValue = marketValue;
    }

    public BigDecimal getPreviousValue() {
        return previousValue;
    }

    public void setPreviousValue(BigDecimal previousValue) {
        this.previousValue = previousValue;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public PositionStatus getStatus() {
        return status;
    }

    public void setStatus(PositionStatus status) {
        this.status = status;
    }

    public Instant getLastMaintDate() {
        return lastMaintDate;
    }

    public void setLastMaintDate(Instant lastMaintDate) {
        this.lastMaintDate = lastMaintDate;
    }

    public String getLastMaintUser() {
        return lastMaintUser;
    }

    public void setLastMaintUser(String lastMaintUser) {
        this.lastMaintUser = lastMaintUser;
    }

    /** Composite primary key matching the COBOL {@code POS-KEY} structure. */
    public static class PositionKey implements Serializable {
        private String portfolioId;
        private LocalDate date;
        private String investmentId;

        public PositionKey() {
        }

        public PositionKey(String portfolioId, LocalDate date, String investmentId) {
            this.portfolioId = portfolioId;
            this.date = date;
            this.investmentId = investmentId;
        }

        public String getPortfolioId() {
            return portfolioId;
        }

        public LocalDate getDate() {
            return date;
        }

        public String getInvestmentId() {
            return investmentId;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof PositionKey that)) {
                return false;
            }
            return Objects.equals(portfolioId, that.portfolioId)
                    && Objects.equals(date, that.date)
                    && Objects.equals(investmentId, that.investmentId);
        }

        @Override
        public int hashCode() {
            return Objects.hash(portfolioId, date, investmentId);
        }
    }
}
