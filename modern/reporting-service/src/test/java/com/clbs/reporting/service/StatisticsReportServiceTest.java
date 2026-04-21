package com.clbs.reporting.service;

import com.clbs.reporting.dto.StatisticsReport;
import com.clbs.reporting.model.BatchStatisticsRecord;
import com.clbs.reporting.model.Db2StatisticsRecord;
import com.clbs.reporting.repository.BatchStatisticsRepository;
import com.clbs.reporting.repository.Db2StatisticsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StatisticsReportServiceTest {

    private Db2StatisticsRepository db2Repo;
    private BatchStatisticsRepository batchRepo;
    private StatisticsReportService service;

    @BeforeEach
    void setUp() {
        db2Repo = mock(Db2StatisticsRepository.class);
        batchRepo = mock(BatchStatisticsRepository.class);
        service = new StatisticsReportService(db2Repo, batchRepo);
    }

    @Test
    void testAverageResponseCalculation() {
        BigDecimal avg = StatisticsReportService.calculateAverageResponse(
                new BigDecimal("100.00"), 50L);
        assertThat(avg).isEqualByComparingTo(new BigDecimal("2.000"));
    }

    @Test
    void testAverageResponseWithZeroCalls() {
        BigDecimal avg = StatisticsReportService.calculateAverageResponse(
                new BigDecimal("100.00"), 0L);
        assertThat(avg).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void testSuccessRateCalculation() {
        BigDecimal rate = StatisticsReportService.calculateSuccessRate(75L, 100L);
        assertThat(rate).isEqualByComparingTo(new BigDecimal("75.00"));
    }

    @Test
    void testSuccessRateWithZeroTotal() {
        BigDecimal rate = StatisticsReportService.calculateSuccessRate(0L, 0L);
        assertThat(rate).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void testDb2StatsAccumulation() {
        Db2StatisticsRecord r1 = new Db2StatisticsRecord();
        r1.setProgramId("RPTPOS00");
        r1.setStartTime(Instant.parse("2024-06-01T09:00:00Z"));
        r1.setRowsRead(100);
        r1.setRowsInserted(10);
        r1.setRowsUpdated(5);
        r1.setRowsDeleted(0);
        r1.setElapsedTime(new BigDecimal("12.50"));
        r1.setCpuTime(new BigDecimal("3.25"));
        Db2StatisticsRecord r2 = new Db2StatisticsRecord();
        r2.setProgramId("RPTAUD00");
        r2.setStartTime(Instant.parse("2024-06-01T10:00:00Z"));
        r2.setRowsRead(200);
        r2.setElapsedTime(new BigDecimal("20.00"));
        r2.setCpuTime(new BigDecimal("5.00"));
        when(db2Repo.findAllByStartTimeBetweenOrderByProgramIdAscStartTimeAsc(any(), any()))
                .thenReturn(List.of(r1, r2));
        when(batchRepo.findAllByProcessDateOrderByJobNameAscSequenceNoAsc(any()))
                .thenReturn(List.of());

        StatisticsReport report = service.generate(LocalDate.of(2024, 6, 1));

        assertThat(report.db2().calls()).isEqualTo(100 + 10 + 5 + 0 + 200);
        assertThat(report.db2().elapsed())
                .isEqualByComparingTo(new BigDecimal("32.50"));
        assertThat(report.db2().cpu()).isEqualByComparingTo(new BigDecimal("8.25"));
        assertThat(report.db2().avgResponse())
                .isEqualByComparingTo(
                        new BigDecimal("32.50").divide(BigDecimal.valueOf(315L), 3, RoundingMode.HALF_UP));
    }

    @Test
    void testBatchStatsAccumulation() {
        when(db2Repo.findAllByStartTimeBetweenOrderByProgramIdAscStartTimeAsc(any(), any()))
                .thenReturn(List.of());
        when(batchRepo.findAllByProcessDateOrderByJobNameAscSequenceNoAsc(any()))
                .thenReturn(List.of(
                        batch(0),
                        batch(0),
                        batch(0),
                        batch(8),
                        batch(12)));

        StatisticsReport report = service.generate(LocalDate.of(2024, 6, 1));

        assertThat(report.batch().totalJobs()).isEqualTo(5L);
        assertThat(report.batch().successCount()).isEqualTo(3L);
        assertThat(report.batch().failedCount()).isEqualTo(2L);
        assertThat(report.batch().successRate())
                .isEqualByComparingTo(new BigDecimal("60.00"));
    }

    private static BatchStatisticsRecord batch(int returnCode) {
        BatchStatisticsRecord r = new BatchStatisticsRecord();
        r.setJobName("JOB" + returnCode);
        r.setProcessDate(LocalDate.of(2024, 6, 1));
        r.setSequenceNo((int) (Math.random() * 1000));
        r.setProgramName("RPTPOS00");
        r.setReturnCode(returnCode);
        return r;
    }
}
