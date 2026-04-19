package com.portfolio.reporting.service;

import com.portfolio.reporting.dto.PositionDetailDTO;
import com.portfolio.reporting.dto.PositionReportDTO;
import com.portfolio.reporting.dto.TransactionSummaryDTO;
import com.portfolio.reporting.entity.Position;
import com.portfolio.reporting.entity.PositionStatus;
import com.portfolio.reporting.entity.Transaction;
import com.portfolio.reporting.entity.TransactionType;
import com.portfolio.reporting.repository.PositionRepository;
import com.portfolio.reporting.repository.TransactionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Translation of {@code src/programs/batch/RPTPOS00.cbl}.
 *
 * <p>COBOL reference (lines 121-150):</p>
 * <ul>
 *   <li>Reads POSITION-MASTER + TRANSACTION-HISTORY sequentially.</li>
 *   <li>Computes change% as
 *       {@code (CURRENT_VALUE - PREVIOUS_VALUE) / PREVIOUS_VALUE * 100}
 *       (a zero-division guard is added here, which the COBOL lacked).</li>
 *   <li>Summarises transactions by type (BU/SL/TR/FE) and writes totals,
 *       exceptions, and metrics.</li>
 * </ul>
 */
@Service
public class PositionReportService {

    static final BigDecimal EXCEPTION_THRESHOLD = new BigDecimal("10");
    private static final int CHANGE_SCALE = 2;

    private final PositionRepository positionRepository;
    private final TransactionRepository transactionRepository;

    public PositionReportService(PositionRepository positionRepository,
                                 TransactionRepository transactionRepository) {
        this.positionRepository = positionRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional(readOnly = true)
    public PositionReportDTO generateDailyPositionReport(LocalDate reportDate) {
        List<Position> positions = positionRepository.findByPositionDate(reportDate);
        List<Transaction> transactions =
                transactionRepository.findByTransactionDateBetween(reportDate, reportDate);

        PositionReportDTO report = new PositionReportDTO();
        report.setReportDate(reportDate);

        BigDecimal totalMarketValue = BigDecimal.ZERO;
        BigDecimal totalCostBasis = BigDecimal.ZERO;
        int activeCount = 0;
        int closedCount = 0;

        List<PositionDetailDTO> details = new ArrayList<>(positions.size());
        List<PositionDetailDTO> exceptions = new ArrayList<>();

        for (Position p : positions) {
            PositionDetailDTO d = toDetail(p);
            details.add(d);

            if (d.getMarketValue() != null) {
                totalMarketValue = totalMarketValue.add(d.getMarketValue());
            }
            if (d.getCostBasis() != null) {
                totalCostBasis = totalCostBasis.add(d.getCostBasis());
            }
            if (p.getStatus() == PositionStatus.ACTIVE) {
                activeCount++;
            } else if (p.getStatus() == PositionStatus.CLOSED) {
                closedCount++;
            }

            if (isException(d)) {
                exceptions.add(d);
            }
        }

        report.setPositionDetails(details);
        report.setExceptions(exceptions);
        report.setTotalMarketValue(totalMarketValue);
        report.setTotalCostBasis(totalCostBasis);
        report.setTotalGainLoss(totalMarketValue.subtract(totalCostBasis));
        report.setTotalPositions(positions.size());
        report.setActiveCount(activeCount);
        report.setClosedCount(closedCount);

        report.setTransactionSummary(summariseTransactions(transactions));
        return report;
    }

    private PositionDetailDTO toDetail(Position p) {
        PositionDetailDTO d = new PositionDetailDTO();
        d.setPortfolioId(trim(p.getPortfolioId()));
        d.setInvestmentId(trim(p.getInvestmentId()));
        d.setDescription(p.getDescription());
        d.setQuantity(p.getQuantity());
        d.setMarketValue(p.getMarketValue());
        d.setPreviousValue(p.getPreviousValue());
        d.setCostBasis(p.getCostBasis());
        d.setChangePercent(calculateChangePercent(p.getMarketValue(), p.getPreviousValue()));
        d.setStatus(p.getStatus() == null ? null : p.getStatus().name());
        return d;
    }

    /**
     * Implements the COBOL formula
     * {@code (CURRENT - PREVIOUS) / PREVIOUS * 100} with a zero-division guard.
     * A null or zero {@code previousValue} yields {@link BigDecimal#ZERO}.
     */
    static BigDecimal calculateChangePercent(BigDecimal currentValue,
                                             BigDecimal previousValue) {
        if (previousValue == null || previousValue.signum() == 0) {
            return BigDecimal.ZERO.setScale(CHANGE_SCALE, RoundingMode.HALF_UP);
        }
        if (currentValue == null) {
            return BigDecimal.ZERO.setScale(CHANGE_SCALE, RoundingMode.HALF_UP);
        }
        return currentValue.subtract(previousValue)
                .divide(previousValue, 6, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(CHANGE_SCALE, RoundingMode.HALF_UP);
    }

    private static boolean isException(PositionDetailDTO d) {
        if (d.getMarketValue() != null && d.getMarketValue().signum() < 0) {
            return true;
        }
        BigDecimal pct = d.getChangePercent();
        if (pct == null) {
            return false;
        }
        return pct.abs().compareTo(EXCEPTION_THRESHOLD) > 0;
    }

    private List<TransactionSummaryDTO> summariseTransactions(List<Transaction> transactions) {
        Map<TransactionType, long[]> counts = new EnumMap<>(TransactionType.class);
        Map<TransactionType, BigDecimal> totals = new EnumMap<>(TransactionType.class);
        for (TransactionType t : TransactionType.values()) {
            counts.put(t, new long[]{0});
            totals.put(t, BigDecimal.ZERO);
        }
        for (Transaction tx : transactions) {
            TransactionType type = tx.getTransactionType();
            if (type == null) {
                continue;
            }
            counts.get(type)[0]++;
            totals.merge(type,
                    tx.getAmount() == null ? BigDecimal.ZERO : tx.getAmount(),
                    BigDecimal::add);
        }

        List<TransactionSummaryDTO> result = new ArrayList<>(TransactionType.values().length);
        for (TransactionType t : TransactionType.values()) {
            result.add(new TransactionSummaryDTO(t.getCode(), counts.get(t)[0], totals.get(t)));
        }
        return result;
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
