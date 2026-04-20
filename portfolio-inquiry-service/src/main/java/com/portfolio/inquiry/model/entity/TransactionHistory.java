package com.portfolio.inquiry.model.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * JPA entity for the {@code TRANSACTION_HISTORY} table.
 *
 * <p>Mirrors {@code TRNREC.cpy}:
 * <ul>
 *   <li>{@link #quantity} / {@link #price}: precision (18,4) (COMP-3 {@code S9(11)V9(4)}).</li>
 *   <li>{@link #amount}: precision (18,2) (COMP-3 {@code S9(13)V9(2)}).</li>
 *   <li>{@link TransactionType}: {@code BU}=Buy, {@code SL}=Sell, {@code TR}=Transfer, {@code FE}=Fee.</li>
 *   <li>{@link TransactionStatus}: {@code P}=Pending, {@code D}=Done, {@code F}=Failed, {@code R}=Reversed.</li>
 * </ul>
 */
@Entity
@Table(name = "TRANSACTION_HISTORY")
public class TransactionHistory {

    public enum TransactionType {
        BU, SL, TR, FE
    }

    public enum TransactionStatus {
        P, D, F, R
    }

    @Id
    @Column(name = "TRANSACTION_ID", columnDefinition = "CHAR(20)", nullable = false)
    private String transactionId;

    @Column(name = "PORTFOLIO_ID", columnDefinition = "CHAR(8)", nullable = false)
    private String portfolioId;

    @Column(name = "TRANSACTION_DATE", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "TRANSACTION_TIME", nullable = false)
    private LocalTime transactionTime;

    @Column(name = "INVESTMENT_ID", columnDefinition = "CHAR(10)", nullable = false)
    private String investmentId;

    @Column(name = "TRANSACTION_TYPE", columnDefinition = "CHAR(2)", nullable = false)
    private String transactionType;

    @Column(name = "QUANTITY", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantity;

    @Column(name = "PRICE", nullable = false, precision = 18, scale = 4)
    private BigDecimal price;

    @Column(name = "AMOUNT", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "CURRENCY_CODE", columnDefinition = "CHAR(3)", nullable = false)
    private String currencyCode;

    @Column(name = "STATUS", columnDefinition = "CHAR(1)", nullable = false)
    private String status;

    @Column(name = "PROCESS_DATE", nullable = false)
    private LocalDateTime processDate;

    @Column(name = "PROCESS_USER", length = 8, nullable = false)
    private String processUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PORTFOLIO_ID", referencedColumnName = "PORTFOLIO_ID",
            insertable = false, updatable = false)
    private PortfolioMaster portfolio;

    public TransactionHistory() {
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(String portfolioId) {
        this.portfolioId = portfolioId;
    }

    public LocalDate getTransactionDate() {
        return transactionDate;
    }

    public void setTransactionDate(LocalDate transactionDate) {
        this.transactionDate = transactionDate;
    }

    public LocalTime getTransactionTime() {
        return transactionTime;
    }

    public void setTransactionTime(LocalTime transactionTime) {
        this.transactionTime = transactionTime;
    }

    public String getInvestmentId() {
        return investmentId;
    }

    public void setInvestmentId(String investmentId) {
        this.investmentId = investmentId;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getProcessDate() {
        return processDate;
    }

    public void setProcessDate(LocalDateTime processDate) {
        this.processDate = processDate;
    }

    public String getProcessUser() {
        return processUser;
    }

    public void setProcessUser(String processUser) {
        this.processUser = processUser;
    }

    public PortfolioMaster getPortfolio() {
        return portfolio;
    }

    public void setPortfolio(PortfolioMaster portfolio) {
        this.portfolio = portfolio;
    }
}
