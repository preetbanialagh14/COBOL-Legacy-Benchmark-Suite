package com.portfolio.reporting.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.portfolio.reporting.dto.StatisticsReportDTO;
import com.portfolio.reporting.entity.BatchJobRecord;
import com.portfolio.reporting.entity.PositionHistory;
import com.portfolio.reporting.repository.BatchJobRecordRepository;
import com.portfolio.reporting.repository.PositionHistoryRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StatisticsReportServiceTest {

    private static final LocalDate DATE = LocalDate.of(2024, 6, 1);

    @Mock private BatchJobRecordRepository batchJobRecordRepository;
    @Mock private PositionHistoryRepository positionHistoryRepository;
    @InjectMocks private StatisticsReportService service;

    @Test
    void elapsedSeconds_parsesHHmmss() {
        BatchJobRecord j = new BatchJobRecord();
        j.setStartTime("010000");
        j.setEndTime("010530");
        assertThat(StatisticsReportService.elapsedSeconds(j)).isEqualTo(330L);
    }

    @Test
    void elapsedSeconds_handlesMidnightRollover() {
        BatchJobRecord j = new BatchJobRecord();
        j.setStartTime("23:59:30");
        j.setEndTime("00:00:30");
        assertThat(StatisticsReportService.elapsedSeconds(j)).isEqualTo(60L);
    }

    @Test
    void elapsedSeconds_returnsNullOnMissing() {
        BatchJobRecord j = new BatchJobRecord();
        j.setStartTime(null);
        j.setEndTime("010000");
        assertThat(StatisticsReportService.elapsedSeconds(j)).isNull();
    }

    @Test
    void generate_computesSuccessRateAndAvgElapsed() {
        BatchJobRecord j1 = job("J1", "D", "010000", "010010"); // 10s success
        BatchJobRecord j2 = job("J2", "D", "010000", "010020"); // 20s success
        BatchJobRecord j3 = job("J3", "E", "010000", "010030"); // 30s failed
        BatchJobRecord j4 = job("J4", "D", null, null);         // success, unmeasured
        when(batchJobRecordRepository.findByProcessDate("20240601"))
                .thenReturn(List.of(j1, j2, j3, j4));
        when(positionHistoryRepository.findByTransDateBetween(DATE, DATE))
                .thenReturn(List.of(history(), history(), history()));

        StatisticsReportDTO r = service.generateStatisticsReport(DATE);

        assertThat(r.getBatchMetrics().getTotalJobs()).isEqualTo(4);
        assertThat(r.getBatchMetrics().getSuccessCount()).isEqualTo(3);
        assertThat(r.getBatchMetrics().getFailedCount()).isEqualTo(1);
        assertThat(r.getBatchMetrics().getSuccessRate())
                .isEqualByComparingTo(new BigDecimal("75.00"));
        assertThat(r.getBatchMetrics().getAvgElapsedTime())
                .isEqualByComparingTo(new BigDecimal("20.00"));
        assertThat(r.getDb2Metrics().getTotalCalls()).isEqualTo(3);
    }

    @Test
    void generate_handlesNoJobs() {
        when(batchJobRecordRepository.findByProcessDate("20240601"))
                .thenReturn(List.of());
        when(positionHistoryRepository.findByTransDateBetween(DATE, DATE))
                .thenReturn(List.of());

        StatisticsReportDTO r = service.generateStatisticsReport(DATE);
        assertThat(r.getBatchMetrics().getSuccessRate())
                .isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(r.getBatchMetrics().getAvgElapsedTime())
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    private static BatchJobRecord job(String name, String status,
                                      String startTime, String endTime) {
        BatchJobRecord j = new BatchJobRecord();
        j.setJobName(name);
        j.setProcessDate("20240601");
        j.setSequenceNo(1);
        j.setStatus(status);
        j.setStartTime(startTime);
        j.setEndTime(endTime);
        return j;
    }

    private static PositionHistory history() {
        PositionHistory h = new PositionHistory();
        h.setAccountNo("ACCT0001");
        h.setPortfolioId("PORT000001");
        h.setTransDate(DATE);
        h.setTransTime(LocalTime.NOON);
        h.setTransType("BU");
        h.setSecurityId("SEC0000001");
        h.setQuantity(new BigDecimal("1.000"));
        h.setPrice(new BigDecimal("1.000"));
        h.setAmount(new BigDecimal("1.00"));
        h.setTotalAmount(new BigDecimal("1.00"));
        h.setCostBasis(new BigDecimal("1.00"));
        h.setGainLoss(new BigDecimal("0.00"));
        h.setProcessDate(DATE);
        h.setProcessTime(LocalTime.NOON);
        h.setProgramId("RPTPOS00");
        h.setUserId("TEST");
        h.setAuditTimestamp(LocalDateTime.of(DATE, LocalTime.NOON));
        return h;
    }
}
