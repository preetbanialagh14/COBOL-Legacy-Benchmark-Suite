package com.clbs.reporting.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * JPA entity for the {@code transactions} table, translated from {@code TRNREC.cpy}.
 * COMP-3 numeric fields are represented as {@link BigDecimal}.
 */
@Entity
@Table(name = "transactions")
@IdClass(TransactionRecord.TransactionKey.class)
public class TransactionRecord {

    @Id
    @Column(name = "trans_date", nullable = false)
    private LocalDate date;

    @Id
    @Column(name = "trans_time", nullable = false)
    private LocalTime time;

    @Id
    @Column(name = "portfolio_id", length = 8, nullable = false)
    private String portfolioId;

    @Id
    @Column(name = "sequence_no", length = 6, nullable = false)
    private String sequenceNo;

    @Column(name = "investment_id", length = 10)
    private String investmentId;

    @Column(name = "trans_type", length = 2, nullable = false)
    @Convert(converter = TransactionTypeConverter.class)
    private TransactionType type;

    @Column(name = "quantity", precision = 15, scale = 4, nullable = false)
    private BigDecimal quantity;

    @Column(name = "price", precision = 15, scale = 4, nullable = false)
    private BigDecimal price;

    @Column(name = "amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "currency", length = 3)
    private String currency;

    @Column(name = "status", length = 1, nullable = false)
    @Convert(converter = TransactionStatusConverter.class)
    private TransactionStatus status;

    @Column(name = "process_date")
    private Instant processDate;

    @Column(name = "process_user", length = 8)
    private String processUser;

    public TransactionRecord() {
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getPortfolioId() {
        return portfolioId;
    }

    public void setPortfolioId(String portfolioId) {
        this.portfolioId = portfolioId;
    }

    public String getSequenceNo() {
        return sequenceNo;
    }

    public void setSequenceNo(String sequenceNo) {
        this.sequenceNo = sequenceNo;
    }

    public String getInvestmentId() {
        return investmentId;
    }

    public void setInvestmentId(String investmentId) {
        this.investmentId = investmentId;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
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

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public Instant getProcessDate() {
        return processDate;
    }

    public void setProcessDate(Instant processDate) {
        this.processDate = processDate;
    }

    public String getProcessUser() {
        return processUser;
    }

    public void setProcessUser(String processUser) {
        this.processUser = processUser;
    }

    /** Composite primary key matching the COBOL {@code TRN-KEY} structure. */
    public static class TransactionKey implements Serializable {
        private LocalDate date;
        private LocalTime time;
        private String portfolioId;
        private String sequenceNo;

        public TransactionKey() {
        }

        public TransactionKey(LocalDate date, LocalTime time, String portfolioId,
                              String sequenceNo) {
            this.date = date;
            this.time = time;
            this.portfolioId = portfolioId;
            this.sequenceNo = sequenceNo;
        }

        public LocalDate getDate() {
            return date;
        }

        public LocalTime getTime() {
            return time;
        }

        public String getPortfolioId() {
            return portfolioId;
        }

        public String getSequenceNo() {
            return sequenceNo;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof TransactionKey that)) {
                return false;
            }
            return Objects.equals(date, that.date)
                    && Objects.equals(time, that.time)
                    && Objects.equals(portfolioId, that.portfolioId)
                    && Objects.equals(sequenceNo, that.sequenceNo);
        }

        @Override
        public int hashCode() {
            return Objects.hash(date, time, portfolioId, sequenceNo);
        }
    }
}
