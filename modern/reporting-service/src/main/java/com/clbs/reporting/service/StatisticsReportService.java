package com.clbs.reporting.service;

import com.clbs.reporting.dto.StatisticsReport;
import com.clbs.reporting.model.BatchStatisticsRecord;
import com.clbs.reporting.model.Db2StatisticsRecord;
import com.clbs.reporting.repository.BatchStatisticsRepository;
import com.clbs.reporting.repository.Db2StatisticsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

/**
 * Modern replacement for {@code RPTSTA00.cbl} &mdash; System Statistics Report.
 *
 * <p>Preserves the COBOL control flow:
 * <ol>
 *   <li>2100-PROCESS-DB2-STATS &rarr; {@link #accumulateDb2}</li>
 *   <li>2200-PROCESS-BATCH-STATS &rarr; {@link #accumulateBatch}</li>
 *   <li>2300-CALCULATE-METRICS &rarr; {@link #calculateAverageResponse} /
 *       {@link #calculateSuccessRate}</li>
 *   <li>2400-WRITE-REPORT &rarr; {@link #generate} (DB2/batch/trend sections)</li>
 * </ol>
 */
@Service
public class StatisticsReportService {

    /** Matches {@code PIC ZZ,ZZ9.999} &mdash; average-response format. */
    public static final int RESPONSE_SCALE = 3;

    /** Matches {@code PIC ZZ9.99} &mdash; success-rate format. */
    public static final int RATE_SCALE = 2;

    private final Db2StatisticsRepository db2StatisticsRepository;
    private final BatchStatisticsRepository batchStatisticsRepository;

    public StatisticsReportService(Db2StatisticsRepository db2StatisticsRepository,
                                   BatchStatisticsRepository batchStatisticsRepository) {
        this.db2StatisticsRepository = db2StatisticsRepository;
        this.batchStatisticsRepository = batchStatisticsRepository;
    }

    @Transactional(readOnly = true)
    public StatisticsReport generate(LocalDate reportDate) {
        Instant from = reportDate.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant to = reportDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        Db2Accumulator db2 = accumulateDb2(from, to);
        BatchAccumulator batch = accumulateBatch(reportDate);

        BigDecimal avgResponse = calculateAverageResponse(db2.elapsed, db2.calls);
        BigDecimal successRate = calculateSuccessRate(batch.success, batch.total);

        Instant trendFrom = reportDate.minusDays(7)
                .atStartOfDay(ZoneOffset.UTC).toInstant();
        Db2Accumulator db2Trend = accumulateDb2(trendFrom, to);
        BatchAccumulator batchTrend = accumulateBatchRange(reportDate.minusDays(7),
                reportDate);

        StatisticsReport.Db2Metrics db2Metrics = new StatisticsReport.Db2Metrics(
                db2.calls, db2.elapsed, db2.cpu, avgResponse);
        StatisticsReport.BatchMetrics batchMetrics = new StatisticsReport.BatchMetrics(
                batch.total, batch.success, batch.failed, successRate);
        StatisticsReport.TrendAnalysis trend = new StatisticsReport.TrendAnalysis(
                calculateAverageResponse(db2Trend.elapsed, db2Trend.calls),
                calculateSuccessRate(batchTrend.success, batchTrend.total));

        return new StatisticsReport(reportDate, db2Metrics, batchMetrics, trend);
    }

    Db2Accumulator accumulateDb2(Instant from, Instant to) {
        Db2Accumulator acc = new Db2Accumulator();
        List<Db2StatisticsRecord> records =
                db2StatisticsRepository
                        .findAllByStartTimeBetweenOrderByProgramIdAscStartTimeAsc(from, to);
        for (Db2StatisticsRecord r : records) {
            acc.calls += nullToZero(r.getRowsRead()) + nullToZero(r.getRowsInserted())
                    + nullToZero(r.getRowsUpdated()) + nullToZero(r.getRowsDeleted());
            acc.elapsed = acc.elapsed.add(nullToZeroDecimal(r.getElapsedTime()));
            acc.cpu = acc.cpu.add(nullToZeroDecimal(r.getCpuTime()));
        }
        return acc;
    }

    BatchAccumulator accumulateBatch(LocalDate date) {
        return toAccumulator(batchStatisticsRepository
                .findAllByProcessDateOrderByJobNameAscSequenceNoAsc(date));
    }

    BatchAccumulator accumulateBatchRange(LocalDate from, LocalDate to) {
        BatchAccumulator acc = new BatchAccumulator();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            BatchAccumulator day = accumulateBatch(d);
            acc.total += day.total;
            acc.success += day.success;
            acc.failed += day.failed;
        }
        return acc;
    }

    private BatchAccumulator toAccumulator(List<BatchStatisticsRecord> records) {
        BatchAccumulator acc = new BatchAccumulator();
        for (BatchStatisticsRecord r : records) {
            acc.total++;
            Integer rc = r.getReturnCode();
            if (rc != null && rc == 0) {
                acc.success++;
            } else {
                acc.failed++;
            }
        }
        return acc;
    }

    /**
     * Exact translation of the COBOL average-response calculation in
     * {@code 2310-CALC-DB2-METRICS}: {@code elapsed / calls}.
     */
    public static BigDecimal calculateAverageResponse(BigDecimal elapsed, long calls) {
        if (calls <= 0) {
            return BigDecimal.ZERO.setScale(RESPONSE_SCALE, RoundingMode.HALF_UP);
        }
        BigDecimal e = elapsed == null ? BigDecimal.ZERO : elapsed;
        return e.divide(BigDecimal.valueOf(calls), RESPONSE_SCALE, RoundingMode.HALF_UP);
    }

    /**
     * Exact translation of the COBOL batch-success-rate calculation in
     * {@code 2320-CALC-BATCH-METRICS}: {@code success / total * 100}.
     */
    public static BigDecimal calculateSuccessRate(long success, long total) {
        if (total <= 0) {
            return BigDecimal.ZERO.setScale(RATE_SCALE, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(success)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), RATE_SCALE, RoundingMode.HALF_UP);
    }

    private static long nullToZero(Integer value) {
        return value == null ? 0L : value.longValue();
    }

    private static BigDecimal nullToZeroDecimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    static final class Db2Accumulator {
        long calls;
        BigDecimal elapsed = BigDecimal.ZERO;
        BigDecimal cpu = BigDecimal.ZERO;
    }

    static final class BatchAccumulator {
        long total;
        long success;
        long failed;
    }
}
