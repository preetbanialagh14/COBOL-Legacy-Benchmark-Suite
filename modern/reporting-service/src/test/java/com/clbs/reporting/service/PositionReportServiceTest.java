package com.clbs.reporting.service;

import com.clbs.reporting.dto.PositionReport;
import com.clbs.reporting.model.PositionRecord;
import com.clbs.reporting.model.PositionStatus;
import com.clbs.reporting.model.TransactionRecord;
import com.clbs.reporting.model.TransactionType;
import com.clbs.reporting.model.TransactionStatus;
import com.clbs.reporting.repository.PositionRepository;
import com.clbs.reporting.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PositionReportServiceTest {

    private PositionRepository positionRepository;
    private TransactionRepository transactionRepository;
    private PositionReportService service;

    @BeforeEach
    void setUp() {
        positionRepository = mock(PositionRepository.class);
        transactionRepository = mock(TransactionRepository.class);
        service = new PositionReportService(positionRepository, transactionRepository);
    }

    @Test
    void testChangePercentageCalculation() {
        BigDecimal pct = PositionReportService.calculateChangePct(
                new BigDecimal("110.00"), new BigDecimal("100.00"));
        assertThat(pct).isEqualByComparingTo(new BigDecimal("10.00"));
    }

    @Test
    void testChangePercentagePreservesBigDecimalPrecision() {
        // Values chosen to expose floating-point rounding if a developer were
        // to use double/float for COMP-3 equivalents.
        BigDecimal currentValue = new BigDecimal("1000.30");
        BigDecimal previousValue = new BigDecimal("1000.10");
        BigDecimal pct = PositionReportService.calculateChangePct(currentValue, previousValue);
        // (1000.30 - 1000.10) / 1000.10 * 100 = 0.019998... -> 0.02 after HALF_UP/scale 2
        assertThat(pct).isEqualByComparingTo(new BigDecimal("0.02"));
        assertThat(pct.scale()).isEqualTo(PositionReportService.CHANGE_PCT_SCALE);
    }

    @Test
    void testZeroPreviousValueHandling() {
        BigDecimal pct = PositionReportService.calculateChangePct(
                new BigDecimal("50.00"), BigDecimal.ZERO);
        assertThat(pct).isEqualByComparingTo(BigDecimal.ZERO);
        pct = PositionReportService.calculateChangePct(
                new BigDecimal("50.00"), null);
        assertThat(pct).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void testEmptyPositionFile() {
        when(positionRepository.findSnapshotForReport(any(), eq(PositionStatus.ACTIVE)))
                .thenReturn(List.of());
        when(transactionRepository.findAllByDateBetweenOrderByDateAscTimeAsc(any(), any()))
                .thenReturn(List.of());
        PositionReport report = service.generate(LocalDate.of(2024, 6, 1));
        assertThat(report.lines()).isEmpty();
        assertThat(report.totals().positionCount()).isZero();
        assertThat(report.totals().totalMarketValue()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(report.changePctTotal()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(report.exceptions()).isEmpty();
    }

    @Test
    void testPositionStatusFiltering() {
        when(positionRepository.findSnapshotForReport(any(), eq(PositionStatus.ACTIVE)))
                .thenReturn(List.of(activePosition()));
        when(transactionRepository.findAllByDateBetweenOrderByDateAscTimeAsc(any(), any()))
                .thenReturn(List.of());
        PositionReport report = service.generate(LocalDate.of(2024, 6, 1));
        assertThat(report.lines()).hasSize(1);
        assertThat(report.lines().get(0).portfolioId()).isEqualTo("PF000001");
    }

    @Test
    void testTransactionSummarization() {
        when(positionRepository.findSnapshotForReport(any(), any()))
                .thenReturn(List.of());
        when(transactionRepository.findAllByDateBetweenOrderByDateAscTimeAsc(any(), any()))
                .thenReturn(List.of(
                        transaction(TransactionType.BUY, "100.00"),
                        transaction(TransactionType.BUY, "150.00"),
                        transaction(TransactionType.SELL, "50.00"),
                        transaction(TransactionType.FEE, "5.00"),
                        transaction(TransactionType.TRANSFER, "10.00")));
        PositionReport report = service.generate(LocalDate.of(2024, 6, 1));
        Map<TransactionType, PositionReport.ActivitySummary> activity = report.activity();
        assertThat(activity.get(TransactionType.BUY).count()).isEqualTo(2L);
        assertThat(activity.get(TransactionType.BUY).amount())
                .isEqualByComparingTo(new BigDecimal("250.00"));
        assertThat(activity.get(TransactionType.SELL).count()).isEqualTo(1L);
        assertThat(activity.get(TransactionType.FEE).count()).isEqualTo(1L);
        assertThat(activity.get(TransactionType.TRANSFER).count()).isEqualTo(1L);
    }

    @Test
    void testExceptionReportingFlagsUnusualChanges() {
        PositionRecord bigMove = activePosition();
        bigMove.setMarketValue(new BigDecimal("1500.00"));
        bigMove.setPreviousValue(new BigDecimal("1000.00"));
        when(positionRepository.findSnapshotForReport(any(), eq(PositionStatus.ACTIVE)))
                .thenReturn(List.of(bigMove));
        when(transactionRepository.findAllByDateBetweenOrderByDateAscTimeAsc(any(), any()))
                .thenReturn(List.of());
        PositionReport report = service.generate(LocalDate.of(2024, 6, 1));
        assertThat(report.exceptions()).isNotEmpty();
        assertThat(report.exceptions().get(0)).contains("Unusual change");
    }

    @Test
    void testExceptionReportingFlagsZeroPreviousValue() {
        PositionRecord zeroPrev = activePosition();
        zeroPrev.setPreviousValue(BigDecimal.ZERO);
        when(positionRepository.findSnapshotForReport(any(), eq(PositionStatus.ACTIVE)))
                .thenReturn(List.of(zeroPrev));
        when(transactionRepository.findAllByDateBetweenOrderByDateAscTimeAsc(any(), any()))
                .thenReturn(List.of());
        PositionReport report = service.generate(LocalDate.of(2024, 6, 1));
        assertThat(report.exceptions()).anyMatch(e -> e.contains("Previous value is zero"));
    }

    @Test
    void testTotalsAggregation() {
        PositionRecord p1 = activePosition();
        p1.setMarketValue(new BigDecimal("100.00"));
        p1.setCostBasis(new BigDecimal("90.00"));
        p1.setPreviousValue(new BigDecimal("95.00"));
        PositionRecord p2 = activePosition();
        p2.setInvestmentId("INV0000002");
        p2.setMarketValue(new BigDecimal("200.00"));
        p2.setCostBasis(new BigDecimal("250.00"));
        p2.setPreviousValue(new BigDecimal("210.00"));
        when(positionRepository.findSnapshotForReport(any(), eq(PositionStatus.ACTIVE)))
                .thenReturn(List.of(p1, p2));
        when(transactionRepository.findAllByDateBetweenOrderByDateAscTimeAsc(any(), any()))
                .thenReturn(List.of());
        PositionReport report = service.generate(LocalDate.of(2024, 6, 1));
        assertThat(report.totals().totalMarketValue())
                .isEqualByComparingTo(new BigDecimal("300.00"));
        assertThat(report.totals().totalCostBasis())
                .isEqualByComparingTo(new BigDecimal("340.00"));
        // (300 - 340) / 340 * 100 = -11.76 (rounded half-up to 2 dp)
        assertThat(report.changePctTotal()).isEqualByComparingTo(
                new BigDecimal("300.00").subtract(new BigDecimal("340.00"))
                        .multiply(BigDecimal.valueOf(100))
                        .divide(new BigDecimal("340.00"), 2, RoundingMode.HALF_UP));
    }

    private PositionRecord activePosition() {
        PositionRecord p = new PositionRecord();
        p.setPortfolioId("PF000001");
        p.setDate(LocalDate.of(2024, 6, 1));
        p.setInvestmentId("INV0000001");
        p.setDescription("ACME CORP");
        p.setQuantity(new BigDecimal("100.0000"));
        p.setCostBasis(new BigDecimal("950.00"));
        p.setMarketValue(new BigDecimal("1000.00"));
        p.setPreviousValue(new BigDecimal("990.00"));
        p.setCurrency("USD");
        p.setStatus(PositionStatus.ACTIVE);
        return p;
    }

    private TransactionRecord transaction(TransactionType type, String amount) {
        TransactionRecord t = new TransactionRecord();
        t.setDate(LocalDate.of(2024, 6, 1));
        t.setTime(LocalTime.NOON);
        t.setPortfolioId("PF000001");
        t.setSequenceNo(String.format("%06d", type.ordinal() + (int) (Math.random() * 1000)));
        t.setInvestmentId("INV0000001");
        t.setType(type);
        t.setQuantity(new BigDecimal("1.0000"));
        t.setPrice(new BigDecimal("1.0000"));
        t.setAmount(new BigDecimal(amount));
        t.setCurrency("USD");
        t.setStatus(TransactionStatus.DONE);
        return t;
    }
}
