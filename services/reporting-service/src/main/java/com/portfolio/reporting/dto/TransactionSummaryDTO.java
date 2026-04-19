package com.portfolio.reporting.dto;

import java.math.BigDecimal;

/**
 * Summary of transaction activity for a given transaction type
 * (BU=Buy, SL=Sell, TR=Transfer, FE=Fee).
 */
public class TransactionSummaryDTO {

    private String transactionType;
    private long count;
    private BigDecimal totalAmount;

    public TransactionSummaryDTO() {
    }

    public TransactionSummaryDTO(String transactionType, long count, BigDecimal totalAmount) {
        this.transactionType = transactionType;
        this.count = count;
        this.totalAmount = totalAmount;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
}
