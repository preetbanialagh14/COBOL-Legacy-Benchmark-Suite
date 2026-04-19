package com.portfolio.reporting.service;

import com.portfolio.reporting.dto.PositionReport;
import com.portfolio.reporting.dto.PositionReport.PerformanceMetrics;
import com.portfolio.reporting.dto.PositionReport.PositionDetail;
import com.portfolio.reporting.dto.PositionReport.PositionException;
import com.portfolio.reporting.dto.PositionReport.ReportHeader;
import com.portfolio.reporting.dto.PositionReport.TransactionSummary;
import com.portfolio.reporting.model.PositionRecord;
import com.portfolio.reporting.model.TransactionRecord;
import com.portfolio.reporting.repository.PositionRepository;
import com.portfolio.reporting.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Translation of RPTPOS00.cbl (Daily Position Report Generator).
 *
 * COBOL flow:
 *   1100-OPEN-FILES:     open POSITION-MASTER / TRANSACTION-HISTORY / REPORT-FILE
 *   2100-READ-POSITIONS: sequential read, 2110-FORMAT-POSITION per record
 *   2200-PROCESS-TRANSACTIONS: summarize transaction activity
 *   2300-WRITE-SUMMARY:  write totals, exceptions and performance metrics
 *
 * Java equivalent uses JPA repositories in place of sequential VSAM I/O.
 */
@Service
public class PositionReportService {

    private static final Logger log = LoggerFactory.getLogger(PositionReportService.class);
    private static final String SOURCE_PROGRAM = "RPTPOS00";
    private static final BigDecimal EXTREME_CHANGE_THRESHOLD = new BigDecimal("50");

    private final PositionRepository positionRepository;
    private final TransactionRepository transactionRepository;

    public PositionReportService(PositionRepository positionRepository,
                                 TransactionRepository transactionRepository) {
        this.positionRepository = positionRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public PositionReport generateDailyPositionReport(LocalDate reportDate) {
        log.info("Generating position report for {}", reportDate);

        List<PositionRecord> positions = positionRepository.findAllByPositionDate(reportDate);
        List<TransactionRecord> transactions = transactionRepository.findByTransactionDate(reportDate);

        List<PositionDetail> details = new ArrayList<>(positions.size());
        List<PositionException> exceptions = new ArrayList<>();
        BigDecimal totalMarketValue = BigDecimal.ZERO;
        BigDecimal totalCostBasis = BigDecimal.ZERO;
        BigDecimal weightedReturnAccumulator = BigDecimal.ZERO;
        int activeCount = 0;

        for (PositionRecord p : positions) {
            BigDecimal previousValue = positionRepository
                    .findMostRecentPreviousMarketValue(p.getPortfolioId(), p.getInvestmentId(), p.getPositionDate())
                    .orElse(null);
            BigDecimal changePct = calculateChangePercent(p.getMarketValue(), previousValue);

            details.add(new PositionDetail(
                    p.getPortfolioId(),
                    p.getInvestmentId(),
                    p.getQuantity(),
                    p.getCostBasis(),
                    p.getMarketValue(),
                    previousValue,
                    changePct,
                    p.getCurrency(),
                    p.getStatus()
            ));

            detectException(p, changePct).ifPresent(exceptions::add);

            BigDecimal mv = nz(p.getMarketValue());
            BigDecimal cb = nz(p.getCostBasis());
            totalMarketValue = totalMarketValue.add(mv);
            totalCostBasis = totalCostBasis.add(cb);
            if (changePct != null) {
                weightedReturnAccumulator = weightedReturnAccumulator.add(mv.multiply(changePct));
            }
            if ("A".equalsIgnoreCase(p.getStatus())) {
                activeCount++;
            }
        }

        BigDecimal weightedAvgReturn = totalMarketValue.signum() == 0
                ? BigDecimal.ZERO
                : weightedReturnAccumulator.divide(totalMarketValue, 4, RoundingMode.HALF_UP);

        return new PositionReport(
                new ReportHeader("DAILY POSITION REPORT", reportDate, LocalDateTime.now(), SOURCE_PROGRAM),
                details,
                summarizeTransactions(transactions),
                exceptions,
                new PerformanceMetrics(
                        totalMarketValue,
                        totalCostBasis,
                        weightedAvgReturn,
                        positions.size(),
                        activeCount,
                        exceptions.size()
                )
        );
    }

    /**
     * Business rule from RPTPOS00.cbl lines 138-140:
     *   change_pct = (current - previous) / previous * 100
     * Returns null when previous value is missing or zero (division by zero guard).
     */
    public BigDecimal calculateChangePercent(BigDecimal current, BigDecimal previous) {
        if (current == null || previous == null) return null;
        if (previous.signum() == 0) return null;
        return current.subtract(previous)
                .divide(previous, 6, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);
    }

    private Optional<PositionException> detectException(PositionRecord p, BigDecimal changePct) {
        if (p.getMarketValue() == null || p.getMarketValue().signum() == 0) {
            return Optional.of(new PositionException(p.getPortfolioId(), p.getInvestmentId(),
                    "Missing or zero market value"));
        }
        if (p.getQuantity() != null && p.getQuantity().signum() < 0) {
            return Optional.of(new PositionException(p.getPortfolioId(), p.getInvestmentId(),
                    "Negative quantity"));
        }
        if (changePct != null && changePct.abs().compareTo(EXTREME_CHANGE_THRESHOLD) > 0) {
            return Optional.of(new PositionException(p.getPortfolioId(), p.getInvestmentId(),
                    "Extreme change percentage: " + changePct));
        }
        return Optional.empty();
    }

    public TransactionSummary summarizeTransactions(List<TransactionRecord> transactions) {
        long buy = 0, sell = 0, transfer = 0, fee = 0;
        BigDecimal buyAmount = BigDecimal.ZERO;
        BigDecimal sellAmount = BigDecimal.ZERO;
        BigDecimal transferAmount = BigDecimal.ZERO;
        BigDecimal feeAmount = BigDecimal.ZERO;

        for (TransactionRecord t : transactions) {
            BigDecimal amount = nz(t.getAmount());
            if (t.getType() == null) continue;
            switch (t.getType()) {
                case BUY -> { buy++; buyAmount = buyAmount.add(amount); }
                case SELL -> { sell++; sellAmount = sellAmount.add(amount); }
                case TRANSFER -> { transfer++; transferAmount = transferAmount.add(amount); }
                case FEE -> { fee++; feeAmount = feeAmount.add(amount); }
            }
        }
        return new TransactionSummary(
                transactions.size(),
                buy, sell, transfer, fee,
                buyAmount, sellAmount, transferAmount, feeAmount
        );
    }

    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
