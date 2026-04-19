package com.portfolio.reporting.service;

import com.portfolio.reporting.dto.StatisticsReport;
import com.portfolio.reporting.model.BatchControlRecord;
import com.portfolio.reporting.model.BatchControlRecord.BatchStatus;
import com.portfolio.reporting.model.Db2StatsRecord;
import com.portfolio.reporting.repository.BatchStatsRepository;
import com.portfolio.reporting.repository.Db2StatsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StatisticsReportServiceTest {

    private Db2StatsRepository db2Repo;
    private BatchStatsRepository batchRepo;
    private StatisticsReportService service;

    @BeforeEach
    void setUp() {
        db2Repo = mock(Db2StatsRepository.class);
        batchRepo = mock(BatchStatsRepository.class);
        service = new StatisticsReportService(db2Repo, batchRepo);
    }

    @Test
    void accumulateDb2_sumsCountersAndAveragesResponse() {
        Db2StatsRecord a = db2("POSUPDT", 100, 1000, new BigDecimal("50.00"));
        Db2StatsRecord b = db2("POSUPDT", 100, 500, new BigDecimal("25.00"));

        StatisticsReport.Db2Metrics m = service.accumulateDb2(List.of(a, b));
        assertThat(m.totalCalls()).isEqualTo(200);
        assertThat(m.totalRowsRead()).isEqualTo(1500);
        assertThat(m.totalElapsedSeconds()).isEqualByComparingTo("75.00");
        // avgResponseMillis = (75 * 1000) / 200 = 375.000
        assertThat(m.averageResponseMillis()).isEqualByComparingTo("375.000");
    }

    @Test
    void accumulateBatch_computesSuccessRatePct() {
        StatisticsReport.BatchMetrics m = service.accumulateBatch(List.of(
                batch("JOB1", BatchStatus.DONE),
                batch("JOB2", BatchStatus.DONE),
                batch("JOB3", BatchStatus.DONE),
                batch("JOB4", BatchStatus.ERROR)
        ));
        assertThat(m.totalJobs()).isEqualTo(4);
        assertThat(m.successfulJobs()).isEqualTo(3);
        assertThat(m.failedJobs()).isEqualTo(1);
        // 3 / 4 * 100 = 75.00
        assertThat(m.successRatePct()).isEqualByComparingTo("75.00");
    }

    @Test
    void accumulateBatch_emptyListReturnsZero() {
        StatisticsReport.BatchMetrics m = service.accumulateBatch(List.of());
        assertThat(m.totalJobs()).isZero();
        assertThat(m.successRatePct()).isEqualByComparingTo("0");
    }

    @Test
    void generateStatisticsReport_queriesWindowsAndReturnsDto() {
        LocalDate date = LocalDate.of(2024, 4, 9);
        when(db2Repo.findByStartTimeBetween(any(), any())).thenReturn(List.of());
        when(batchRepo.findByProcessDate(eq(date))).thenReturn(List.of());
        when(batchRepo.findByProcessDateBetween(any(), any())).thenReturn(List.of());

        StatisticsReport report = service.generateStatisticsReport(date);
        assertThat(report.header().reportDate()).isEqualTo(date);
        assertThat(report.db2().totalCalls()).isZero();
        assertThat(report.trends().windowDays()).isEqualTo(7);
    }

    private Db2StatsRecord db2(String program, long calls, long rowsRead, BigDecimal elapsed) {
        Db2StatsRecord s = new Db2StatsRecord();
        s.setProgramId(program);
        s.setCallCount(calls);
        s.setRowsRead(rowsRead);
        s.setElapsedTime(elapsed);
        s.setStartTime(LocalDateTime.of(2024, 4, 9, 10, 0));
        return s;
    }

    private BatchControlRecord batch(String job, BatchStatus status) {
        BatchControlRecord b = new BatchControlRecord();
        b.setId(new BatchControlRecord.BatchKey(job, LocalDate.of(2024, 4, 9), 1));
        b.setStatus(status);
        b.setStartTime(LocalTime.of(10, 0));
        b.setEndTime(LocalTime.of(10, 5));
        return b;
    }
}
