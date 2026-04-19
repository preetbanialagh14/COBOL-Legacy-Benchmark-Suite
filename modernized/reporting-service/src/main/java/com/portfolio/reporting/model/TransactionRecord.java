package com.portfolio.reporting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Translated from COBOL copybook TRNREC.cpy.
 * Maps to DB2 table TRANSACTION_HISTORY.
 */
@Entity
@Table(name = "TRANSACTION_HISTORY")
public class TransactionRecord {

    @Id
    @Column(name = "TRANSACTION_ID", length = 20, nullable = false)
    private String transactionId;

    @Column(name = "PORTFOLIO_ID", length = 8, nullable = false)
    private String portfolioId;

    @Column(name = "TRANSACTION_DATE", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "TRANSACTION_TIME", nullable = false)
    private LocalTime transactionTime;

    @Column(name = "SEQUENCE_NO", length = 6)
    private String sequenceNo;

    @Column(name = "INVESTMENT_ID", length = 10, nullable = false)
    private String investmentId;

    @Column(name = "TRANSACTION_TYPE", length = 2, nullable = false)
    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @Column(name = "QUANTITY", nullable = false, precision = 18, scale = 4)
    private BigDecimal quantity;

    @Column(name = "PRICE", nullable = false, precision = 18, scale = 4)
    private BigDecimal price;

    @Column(name = "AMOUNT", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name = "CURRENCY_CODE", nullable = false, length = 3)
    private String currency;

    @Column(name = "STATUS", length = 1, nullable = false)
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    @Column(name = "PROCESS_DATE", nullable = false)
    private LocalDateTime processDate;

    @Column(name = "PROCESS_USER", nullable = false, length = 8)
    private String processUser;

    public TransactionRecord() {}

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public String getPortfolioId() { return portfolioId; }
    public void setPortfolioId(String portfolioId) { this.portfolioId = portfolioId; }

    public LocalDate getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDate transactionDate) { this.transactionDate = transactionDate; }

    public LocalTime getTransactionTime() { return transactionTime; }
    public void setTransactionTime(LocalTime transactionTime) { this.transactionTime = transactionTime; }

    public String getSequenceNo() { return sequenceNo; }
    public void setSequenceNo(String sequenceNo) { this.sequenceNo = sequenceNo; }

    public String getInvestmentId() { return investmentId; }
    public void setInvestmentId(String investmentId) { this.investmentId = investmentId; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public TransactionStatus getStatus() { return status; }
    public void setStatus(TransactionStatus status) { this.status = status; }

    public LocalDateTime getProcessDate() { return processDate; }
    public void setProcessDate(LocalDateTime processDate) { this.processDate = processDate; }

    public String getProcessUser() { return processUser; }
    public void setProcessUser(String processUser) { this.processUser = processUser; }

    /** Transaction types from TRNREC.cpy: BU=Buy, SL=Sell, TR=Transfer, FE=Fee. */
    public enum TransactionType {
        BUY("BU"),
        SELL("SL"),
        TRANSFER("TR"),
        FEE("FE");

        private final String code;

        TransactionType(String code) {
            this.code = code;
        }

        public String getCode() {
            return code;
        }

        public static TransactionType fromCode(String code) {
            if (code == null) return null;
            for (TransactionType t : values()) {
                if (t.code.equalsIgnoreCase(code)) return t;
            }
            throw new IllegalArgumentException("Unknown transaction type code: " + code);
        }
    }

    /** Transaction statuses from TRNREC.cpy: P=Pending, D=Done, F=Failed, R=Reversed. */
    public enum TransactionStatus {
        PENDING("P"),
        DONE("D"),
        FAILED("F"),
        REVERSED("R");

        private final String code;

        TransactionStatus(String code) {
            this.code = code;
        }

        public String getCode() {
            return code;
        }

        public static TransactionStatus fromCode(String code) {
            if (code == null) return null;
            for (TransactionStatus s : values()) {
                if (s.code.equalsIgnoreCase(code)) return s;
            }
            throw new IllegalArgumentException("Unknown transaction status code: " + code);
        }
    }
}
