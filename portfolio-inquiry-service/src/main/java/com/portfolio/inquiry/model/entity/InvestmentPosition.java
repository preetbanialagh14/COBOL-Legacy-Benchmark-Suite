package com.portfolio.inquiry.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * JPA entity for the {@code INVESTMENT_POSITIONS} table.
 *
 * <p>Mirrors {@code POSREC.cpy} – {@link #quantity} uses precision (18,4),
 * {@link #costBasis} and {@link #marketValue} use (18,2), exactly matching the
 * COMP-3 {@code PIC S9(11)V9(4)} / {@code PIC S9(13)V9(2)} fields.</p>
 */
@Entity
@Table(name = "INVESTMENT_POSITIONS")
@IdClass(InvestmentPositionId.class)
public class InvestmentPosition {

    @Id
    @Column(name = "PORTFOLIO_ID", columnDefinition = "CHAR(8)", nullable = false)
    private String portfolioId;

    @Id
    @Column(name = "INVESTMENT_ID", columnDefinition = "CHAR(10)", nullable = false)
    private String investmentId;

    @Id
    @Column(name = "POSITION_DATE", nullable = false)
    private LocalDate positionDate;

    @Column(name = "QUANTITY", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantity;

    @Column(name = "COST_BASIS", nullable = false, precision = 18, scale = 2)
    private BigDecimal costBasis;

    @Column(name = "MARKET_VALUE", nullable = false, precision = 18, scale = 2)
    private BigDecimal marketValue;

    @Column(name = "CURRENCY_CODE", columnDefinition = "CHAR(3)", nullable = false)
    private String currencyCode;

    @Column(name = "POS_STATUS", columnDefinition = "CHAR(1)", nullable = false)
    private String posStatus;

    @Column(name = "LAST_MAINT_DATE", nullable = false)
    private LocalDateTime lastMaintDate;

    @Column(name = "LAST_MAINT_USER", length = 8, nullable = false)
    private String lastMaintUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PORTFOLIO_ID", referencedColumnName = "PORTFOLIO_ID",
            insertable = false, updatable = false)
    private PortfolioMaster portfolio;

    public InvestmentPosition() {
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

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getPosStatus() {
        return posStatus;
    }

    public void setPosStatus(String posStatus) {
        this.posStatus = posStatus;
    }

    public LocalDateTime getLastMaintDate() {
        return lastMaintDate;
    }

    public void setLastMaintDate(LocalDateTime lastMaintDate) {
        this.lastMaintDate = lastMaintDate;
    }

    public String getLastMaintUser() {
        return lastMaintUser;
    }

    public void setLastMaintUser(String lastMaintUser) {
        this.lastMaintUser = lastMaintUser;
    }

    public PortfolioMaster getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(PortfolioMaster portfolio) {
        this.portfolio = portfolio;
    }
}
