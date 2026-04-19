package com.portfolio.reporting.service;

import com.portfolio.reporting.dto.PositionReport.ReportHeader;
import com.portfolio.reporting.dto.StatisticsReport;
import com.portfolio.reporting.dto.StatisticsReport.BatchMetrics;
import com.portfolio.reporting.dto.StatisticsReport.DailyPoint;
import com.portfolio.reporting.dto.StatisticsReport.Db2Metrics;
import com.portfolio.reporting.dto.StatisticsReport.TrendAnalysis;
import com.portfolio.reporting.model.BatchControlRecord;
import com.portfolio.reporting.model.BatchControlRecord.BatchStatus;
import com.portfolio.reporting.model.Db2StatsRecord;
import com.portfolio.reporting.repository.BatchStatsRepository;
import com.portfolio.reporting.repository.Db2StatsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Translation of RPTSTA00.cbl (System Statistics Report Generator).
 *
 * COBOL flow:
 *   2110-ACCUMULATE-DB2-METRICS
 *   2210-ACCUMULATE-BATCH-METRICS
 *   2300-CALCULATE-DERIVED-METRICS (avg response, success rate, trend)
 */
@Service
public class StatisticsReportService {

    private static final Logger log = LoggerFactory.getLogger(StatisticsReportService.class);
    private static final String SOURCE_PROGRAM = "RPTSTA00";
    private static final int TREND_WINDOW_DAYS = 7;
    private static final BigDecimal THOUSAND = BigDecimal.valueOf(1000);

    private final Db2StatsRepository db2StatsRepository;
    private final BatchStatsRepository batchStatsRepository;

    public StatisticsReportService(Db2StatsRepository db2StatsRepository,
                                   BatchStatsRepository batchStatsRepository) {
        this.db2StatsRepository = db2StatsRepository;
        this.batchStatsRepository = batchStatsRepository;
    }

    @Transactional(readOnly = true)
    public StatisticsReport generateStatisticsReport(LocalDate reportDate) {
        log.info("Generating statistics report for {}", reportDate);

        LocalDateTime dayStart = reportDate.atStartOfDay();
        LocalDateTime dayEnd = reportDate.plusDays(1).atStartOfDay();

        List<Db2StatsRecord> db2Stats = db2StatsRepository.findByStartTimeBetween(dayStart, dayEnd);
        List<BatchControlRecord> batchStats = batchStatsRepository.findByProcessDate(reportDate);

        Db2Metrics db2 = accumulateDb2(db2Stats);
        BatchMetrics batch = accumulateBatch(batchStats);
        TrendAnalysis trends = computeTrends(reportDate);

        return new StatisticsReport(
                new ReportHeader("SYSTEM STATISTICS AND PERFORMANCE REPORT",
                        reportDate, LocalDateTime.now(), SOURCE_PROGRAM),
                db2, batch, trends
        );
    }

    public Db2Metrics accumulateDb2(List<Db2StatsRecord> stats) {
        long calls = 0, rRead = 0, rIns = 0, rUpd = 0, rDel = 0, commits = 0, rollbacks = 0;
        BigDecimal elapsed = BigDecimal.ZERO;
        BigDecimal cpu = BigDecimal.ZERO;
        BigDecimal wait = BigDecimal.ZERO;

        for (Db2StatsRecord s : stats) {
            calls += s.getCallCount();
            rRead += s.getRowsRead();
            rIns += s.getRowsInserted();
            rUpd += s.getRowsUpdated();
            rDel += s.getRowsDeleted();
            commits += s.getCommits();
            rollbacks += s.getRollbacks();
            if (s.getElapsedTime() != null) elapsed = elapsed.add(s.getElapsedTime());
            if (s.getCpuTime() != null) cpu = cpu.add(s.getCpuTime());
            if (s.getWaitTime() != null) wait = wait.add(s.getWaitTime());
        }

        BigDecimal avgResponseMillis = calls == 0
                ? BigDecimal.ZERO
                : elapsed.multiply(THOUSAND)
                         .divide(BigDecimal.valueOf(calls), 3, RoundingMode.HALF_UP);

        return new Db2Metrics(calls, rRead, rIns, rUpd, rDel, commits, rollbacks,
                elapsed, cpu, wait, avgResponseMillis);
    }

    public BatchMetrics accumulateBatch(List<BatchControlRecord> batches) {
        long total = batches.size();
        long success = 0;
        long failed = 0;
        BigDecimal elapsed = BigDecimal.ZERO;
        for (BatchControlRecord b : batches) {
            if (b.getStatus() == BatchStatus.DONE) success++;
            if (b.getStatus() == BatchStatus.ERROR) failed++;
            if (b.getStartTime() != null && b.getEndTime() != null) {
                long seconds = java.time.Duration.between(b.getStartTime(), b.getEndTime()).getSeconds();
                elapsed = elapsed.add(BigDecimal.valueOf(seconds));
            }
        }
        BigDecimal successRate = total == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(success)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
        return new BatchMetrics(total, success, failed, successRate, elapsed);
    }

    public TrendAnalysis computeTrends(LocalDate reportDate) {
        LocalDate trendStart = reportDate.minusDays(TREND_WINDOW_DAYS - 1L);
        LocalDateTime windowStart = trendStart.atStartOfDay();
        LocalDateTime windowEnd = reportDate.plusDays(1).atStartOfDay();

        List<Db2StatsRecord> windowDb2 = db2StatsRepository.findByStartTimeBetween(windowStart, windowEnd);
        List<BatchControlRecord> windowBatch = batchStatsRepository
                .findByProcessDateBetween(trendStart, reportDate);

        Map<LocalDate, BigDecimal> db2CallsByDay = new TreeMap<>();
        for (Db2StatsRecord s : windowDb2) {
            LocalDate day = s.getStartTime() == null ? reportDate : s.getStartTime().toLocalDate();
            db2CallsByDay.merge(day, BigDecimal.valueOf(s.getCallCount()), BigDecimal::add);
        }
        Map<LocalDate, BigDecimal> batchJobsByDay = new TreeMap<>();
        for (BatchControlRecord b : windowBatch) {
            batchJobsByDay.merge(b.getProcessDate(), BigDecimal.ONE, BigDecimal::add);
        }

        List<DailyPoint> db2Points = toPoints(db2CallsByDay);
        List<DailyPoint> batchPoints = toPoints(batchJobsByDay);

        BigDecimal avgDb2 = movingAverage(db2CallsByDay.values());
        BigDecimal avgBatch = movingAverage(batchJobsByDay.values());

        return new TrendAnalysis(TREND_WINDOW_DAYS, db2Points, batchPoints, avgDb2, avgBatch);
    }

    private List<DailyPoint> toPoints(Map<LocalDate, BigDecimal> byDay) {
        List<DailyPoint> out = new ArrayList<>(byDay.size());
        for (Map.Entry<LocalDate, BigDecimal> e : byDay.entrySet()) {
            out.add(new DailyPoint(e.getKey().toString(), e.getValue()));
        }
        return out;
    }

    private BigDecimal movingAverage(java.util.Collection<BigDecimal> values) {
        if (values.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = BigDecimal.ZERO;
        for (BigDecimal v : values) sum = sum.add(v);
        return sum.divide(BigDecimal.valueOf(values.size()), 2, RoundingMode.HALF_UP);
    }

    // Kept for backwards-compat test hooks.
    @SuppressWarnings("unused")
    private Map<String, Long> empty() { return new HashMap<>(); }
}
