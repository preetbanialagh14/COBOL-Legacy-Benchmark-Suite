package com.portfolio.inquiry.testdata;

import com.portfolio.inquiry.model.PositionRecord;
import com.portfolio.inquiry.model.TransactionHistory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Java port of src/programs/test/TSTGEN00.cbl.
 *
 * TSTGEN00 supports four test types (lines 76-79):
 * <ul>
 *   <li>PORTFOLIO &mdash; portfolio records (WS-PORTFOLIO-DATA lines 94-99)</li>
 *   <li>TRANSACTN &mdash; transactions (WS-TRANSACTION-DATA lines 101-106)</li>
 *   <li>ERROR     &mdash; deliberately malformed records</li>
 *   <li>VOLUME    &mdash; bulk volume/performance data</li>
 * </ul>
 */
public final class TestDataGenerator {

    public enum TestType {
        PORTFOLIO, TRANSACTN, ERROR, VOLUME
    }

    private final Random random;

    public TestDataGenerator() {
        this(42L);
    }

    public TestDataGenerator(long seed) {
        this.random = new Random(seed);
    }

    /** Generate records matching the requested {@link TestType}. */
    public List<PositionRecord> generate(TestType type, int count, String accountNo) {
        return switch (type) {
            case PORTFOLIO, VOLUME -> portfolio(count, accountNo);
            case ERROR -> errorPortfolio(count, accountNo);
            case TRANSACTN -> List.of();
        };
    }

    /** Generates transaction history rows for the TRANSACTN / VOLUME test types. */
    public List<TransactionHistory> generateTransactions(TestType type, int count, String accountNo,
                                                         String portfolioId) {
        return switch (type) {
            case TRANSACTN, VOLUME -> transactions(count, accountNo, portfolioId, false);
            case ERROR -> transactions(count, accountNo, portfolioId, true);
            case PORTFOLIO -> List.of();
        };
    }

    public PositionRecord portfolio(String accountNo) {
        return portfolio(1, accountNo).get(0);
    }

    public TransactionHistory transaction(String accountNo, String portfolioId) {
        return transactions(1, accountNo, portfolioId, false).get(0);
    }

    private List<PositionRecord> portfolio(int count, String accountNo) {
        List<PositionRecord> records = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            PositionRecord p = new PositionRecord();
            p.setPortfolioId(pad("PF" + (1000 + i), 8));
            p.setInvestmentId(pad("INV" + (1000 + i), 10));
            p.setPositionDate(LocalDate.now().minusDays(i));
            p.setAccountNo(pad(accountNo, 10));
            p.setInvestmentName("Fund " + (1000 + i));
            p.setQuantity(BigDecimal.valueOf(100 + random.nextInt(900)).setScale(4));
            p.setCostBasis(BigDecimal.valueOf(1000 + random.nextInt(9000)).setScale(2));
            p.setMarketValue(BigDecimal.valueOf(1500 + random.nextInt(9000)).setScale(2));
            p.setCurrencyCode("USD");
            p.setStatus("A"); // POSREC.cpy POS-STATUS-ACTIVE
            p.setLastMaintDate(LocalDateTime.now());
            p.setLastMaintUser("TSTGEN00");
            records.add(p);
        }
        return records;
    }

    private List<PositionRecord> errorPortfolio(int count, String accountNo) {
        List<PositionRecord> records = portfolio(count, accountNo);
        // Deliberately flip status to an unknown value to exercise validation paths.
        records.forEach(p -> p.setStatus("X"));
        return records;
    }

    private List<TransactionHistory> transactions(int count, String accountNo,
                                                  String portfolioId, boolean withErrors) {
        List<TransactionHistory> rows = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            TransactionHistory t = new TransactionHistory();
            t.setAccountNo(pad(accountNo, 10));
            t.setPortfolioId(pad(portfolioId, 10));
            t.setTransDate(LocalDate.now().minusDays(i));
            t.setTransTime(LocalTime.of(9 + (i % 8), 0));
            t.setTransType(i % 2 == 0 ? "BU" : "SL");
            t.setSecurityId(pad("SEC" + (1000 + i), 12));
            BigDecimal units = BigDecimal.valueOf(10 + random.nextInt(500)).setScale(4);
            BigDecimal price = BigDecimal.valueOf(10 + random.nextInt(500)).setScale(4);
            BigDecimal amount = units.multiply(price).setScale(2, java.math.RoundingMode.HALF_UP);
            t.setTransUnits(units);
            t.setTransPrice(price);
            t.setTransAmount(amount);
            t.setFees(BigDecimal.ZERO.setScale(2));
            t.setTotalAmount(amount);
            t.setCostBasis(amount);
            t.setGainLoss(BigDecimal.ZERO.setScale(2));
            t.setProcessDate(LocalDate.now());
            t.setProcessTime(LocalTime.now());
            t.setProgramId("TSTGEN00");
            t.setUserId("TESTUSER");
            t.setAuditTimestamp(LocalDateTime.now());
            if (withErrors && i % 3 == 0) {
                // Simulate a malformed row (negative amount).
                t.setTransAmount(amount.negate());
            }
            rows.add(t);
        }
        return rows;
    }

    private static String pad(String value, int length) {
        if (value.length() >= length) {
            return value.substring(0, length);
        }
        StringBuilder sb = new StringBuilder(value);
        while (sb.length() < length) {
            sb.append(' ');
        }
        return sb.toString();
    }
}
