package com.clbs.reporting.service;

import com.clbs.reporting.dto.PositionReport;
import com.clbs.reporting.model.PositionRecord;
import com.clbs.reporting.model.PositionStatus;
import com.clbs.reporting.model.TransactionRecord;
import com.clbs.reporting.model.TransactionType;
import com.clbs.reporting.repository.PositionRepository;
import com.clbs.reporting.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Modern replacement for {@code RPTPOS00.cbl} &mdash; Daily Position Report.
 *
 * <p>Preserves the COBOL control flow of the 2000-PROCESS-REPORT paragraph:
 * <ol>
 *   <li>2100-READ-POSITIONS &rarr; {@link #readPositions}</li>
 *   <li>2200-PROCESS-TRANSACTIONS &rarr; {@link #summarizeActivity}</li>
 *   <li>2300-WRITE-SUMMARY &rarr; {@link #generate} (totals/exceptions/metrics)</li>
 * </ol>
 *
 * <p>All money math uses {@link BigDecimal} to preserve the exact precision of
 * the underlying COMP-3 packed-decimal fields.</p>
 */
@Service
public class PositionReportService {

    /** Matches {@code PIC +ZZ9.99} &mdash; 2-decimal change-percent. */
    public static final int CHANGE_PCT_SCALE = 2;

    /** Matches {@code PIC $$$$,$$$,$$9.99} &mdash; 2-decimal money. */
    public static final int MONEY_SCALE = 2;

    private final PositionRepository positionRepository;
    private final TransactionRepository transactionRepository;

    public PositionReportService(PositionRepository positionRepository,
                                 TransactionRepository transactionRepository) {
        this.positionRepository = positionRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public PositionReport generate(LocalDate reportDate) {
        List<PositionRecord> positions = readPositions(reportDate);
        List<PositionReport.PositionLine> lines = new ArrayList<>(positions.size());
        List<String> exceptions = new ArrayList<>();
        BigDecimal totalMarketValue = BigDecimal.ZERO;
        BigDecimal totalCostBasis = BigDecimal.ZERO;

        for (PositionRecord position : positions) {
            BigDecimal current = nullToZero(position.getMarketValue());
            BigDecimal previous = nullToZero(position.getPreviousValue());
            BigDecimal change = calculateChangePct(current, previous);

            lines.add(new PositionReport.PositionLine(
                    position.getPortfolioId(),
                    position.getDescription(),
                    position.getQuantity(),
                    current,
                    previous,
                    change));

            totalMarketValue = totalMarketValue.add(current);
            totalCostBasis = totalCostBasis.add(nullToZero(position.getCostBasis()));

            if (previous.signum() == 0) {
                exceptions.add("Previous value is zero for portfolio "
                        + position.getPortfolioId() + " / investment "
                        + position.getInvestmentId());
            } else if (change.abs().compareTo(BigDecimal.valueOf(20)) >= 0) {
                exceptions.add("Unusual change " + change + "% for portfolio "
                        + position.getPortfolioId() + " / investment "
                        + position.getInvestmentId());
            }
        }

        Map<TransactionType, PositionReport.ActivitySummary> activity =
                summarizeActivity(reportDate);
        BigDecimal totalChange = totalCostBasis.signum() == 0
                ? BigDecimal.ZERO
                : totalMarketValue.subtract(totalCostBasis)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(totalCostBasis, CHANGE_PCT_SCALE, RoundingMode.HALF_UP);

        return new PositionReport(
                reportDate,
                lines,
                new PositionReport.Totals(lines.size(), totalMarketValue, totalCostBasis),
                exceptions,
                activity,
                totalChange);
    }

    /** Replaces {@code 2100-READ-POSITIONS} &mdash; active positions ordered by portfolio. */
    List<PositionRecord> readPositions(LocalDate reportDate) {
        return positionRepository.findSnapshotForReport(reportDate, PositionStatus.ACTIVE);
    }

    /** Replaces {@code 2200-PROCESS-TRANSACTIONS} &mdash; summary by transaction type. */
    Map<TransactionType, PositionReport.ActivitySummary> summarizeActivity(LocalDate date) {
        List<TransactionRecord> transactions =
                transactionRepository.findAllByDateBetweenOrderByDateAscTimeAsc(date, date);
        Map<TransactionType, PositionReport.ActivitySummary> summary =
                new EnumMap<>(TransactionType.class);
        for (TransactionType type : TransactionType.values()) {
            summary.put(type, new PositionReport.ActivitySummary(0L, BigDecimal.ZERO));
        }
        for (TransactionRecord trn : transactions) {
            PositionReport.ActivitySummary current = summary.get(trn.getType());
            summary.put(trn.getType(), new PositionReport.ActivitySummary(
                    current.count() + 1L,
                    current.amount().add(nullToZero(trn.getAmount()))));
        }
        return summary;
    }

    /**
     * Exact translation of the COBOL {@code COMPUTE WS-POS-CHANGE-PCT} expression:
     * <pre>
     *   COMPUTE WS-POS-CHANGE-PCT =
     *       (POS-CURRENT-VALUE - POS-PREVIOUS-VALUE) /
     *        POS-PREVIOUS-VALUE * 100
     * </pre>
     * Returns zero if the previous value is zero to avoid the divide-by-zero that
     * would abend the legacy program; callers receive a flagged exception instead.
     */
    public static BigDecimal calculateChangePct(BigDecimal currentValue,
                                                BigDecimal previousValue) {
        BigDecimal previous = nullToZero(previousValue);
        if (previous.signum() == 0) {
            return BigDecimal.ZERO.setScale(CHANGE_PCT_SCALE, RoundingMode.HALF_UP);
        }
        BigDecimal current = nullToZero(currentValue);
        return current.subtract(previous)
                .multiply(BigDecimal.valueOf(100))
                .divide(previous, CHANGE_PCT_SCALE, RoundingMode.HALF_UP);
    }

    private static BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
