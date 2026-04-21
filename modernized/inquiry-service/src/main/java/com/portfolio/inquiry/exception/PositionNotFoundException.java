package com.portfolio.inquiry.exception;

/**
 * Thrown when INQPORT.cbl would have hit the NO-POSITION path
 * (src/programs/online/INQPORT.cbl lines 96-101). Maps to HTTP 404.
 */
public class PositionNotFoundException extends RuntimeException {

    private final String accountNo;

    public PositionNotFoundException(String accountNo) {
        super("Position not found for account");
        this.accountNo = accountNo;
    }

    public String getAccountNo() {
        return accountNo;
    }
}
