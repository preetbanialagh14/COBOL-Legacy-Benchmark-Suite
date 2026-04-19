package com.portfolio.reporting.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.portfolio.reporting.dto.PositionReportDTO;
import com.portfolio.reporting.dto.TransactionSummaryDTO;
import com.portfolio.reporting.entity.Position;
import com.portfolio.reporting.entity.PositionStatus;
import com.portfolio.reporting.entity.Transaction;
import com.portfolio.reporting.entity.TransactionStatus;
import com.portfolio.reporting.entity.TransactionType;
import com.portfolio.reporting.repository.PositionRepository;
import com.portfolio.reporting.repository.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PositionReportServiceTest {

    private static final LocalDate DATE = LocalDate.of(2024, 6, 1);

    @Mock private PositionRepository positionRepository;
    @Mock private TransactionRepository transactionRepository;

    @InjectMocks private PositionReportService service;

    @Test
    void changePercent_guardsAgainstZeroPreviousValue() {
        assertThat(PositionReportService.calculateChangePercent(
                new BigDecimal("100"), BigDecimal.ZERO))
                .isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(PositionReportService.calculateChangePercent(
                new BigDecimal("100"), null))
                .isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void changePercent_matchesCobolFormula() {
        BigDecimal current = new BigDecimal("110");
        BigDecimal prev = new BigDecimal("100");
        assertThat(PositionReportService.calculateChangePercent(current, prev))
                .isEqualByComparingTo(new BigDecimal("10.00"));

        BigDecimal down = PositionReportService.calculateChangePercent(
                new BigDecimal("80"), new BigDecimal("100"));
        assertThat(down).isEqualByComparingTo(new BigDecimal("-20.00"));
    }

    @Test
    void generate_buildsExpectedReport() {
        Position p1 = position("P0000001", "INV0000001", "LONG A", "100", "120",
                "100", "90", PositionStatus.ACTIVE);
        Position p2 = position("P0000002", "INV0000002", "LONG B", "50", "40",
                "100", "100", PositionStatus.CLOSED);
        Position p3 = position("P0000003", "INV0000003", "LONG C", "10", "10",
                "0", "0", PositionStatus.ACTIVE);
        when(positionRepository.findByPositionDate(DATE)).thenReturn(List.of(p1, p2, p3));

        when(transactionRepository.findByTransactionDateBetween(DATE, DATE))
                .thenReturn(List.of(
                        txn("T1", TransactionType.BUY, "500"),
                        txn("T2", TransactionType.BUY, "250"),
                        txn("T3", TransactionType.SELL, "100"),
                        txn("T4", TransactionType.FEE, "5")));

        PositionReportDTO report = service.generateDailyPositionReport(DATE);

        assertThat(report.getReportDate()).isEqualTo(DATE);
        assertThat(report.getTotalPositions()).isEqualTo(3);
        assertThat(report.getActiveCount()).isEqualTo(2);
        assertThat(report.getClosedCount()).isEqualTo(1);
        assertThat(report.getTotalMarketValue())
                .isEqualByComparingTo(new BigDecimal("170"));
        assertThat(report.getTotalCostBasis())
                .isEqualByComparingTo(new BigDecimal("200"));
        assertThat(report.getTotalGainLoss())
                .isEqualByComparingTo(new BigDecimal("-30"));

        // Exceptions: p1 (+20%) and p2 (-60%) both exceed 10%. p3 has 0% because
        // previousValue is zero -> guard returns 0%, so it's not an exception.
        assertThat(report.getExceptions())
                .extracting("portfolioId")
                .containsExactlyInAnyOrder("P0000001", "P0000002");

        Map<String, TransactionSummaryDTO> summaries = report.getTransactionSummary()
                .stream().collect(Collectors.toMap(
                        TransactionSummaryDTO::getTransactionType, t -> t));
        assertThat(summaries.get("BU").getCount()).isEqualTo(2);
        assertThat(summaries.get("BU").getTotalAmount())
                .isEqualByComparingTo("750");
        assertThat(summaries.get("SL").getCount()).isEqualTo(1);
        assertThat(summaries.get("SL").getTotalAmount())
                .isEqualByComparingTo("100");
        assertThat(summaries.get("TR").getCount()).isZero();
        assertThat(summaries.get("FE").getTotalAmount())
                .isEqualByComparingTo("5");
    }

    @Test
    void generate_negativeMarketValueIsException() {
        Position p = position("P9", "INV9", "Bad", "1", "-5", "-5", "5",
                PositionStatus.ACTIVE);
        when(positionRepository.findByPositionDate(DATE)).thenReturn(List.of(p));
        when(transactionRepository.findByTransactionDateBetween(any(), any()))
                .thenReturn(List.of());

        PositionReportDTO report = service.generateDailyPositionReport(DATE);
        assertThat(report.getExceptions()).hasSize(1);
    }

    private static Position position(String portfolioId, String investmentId,
                                     String description, String qty,
                                     String marketValue, String costBasis,
                                     String previousValue, PositionStatus status) {
        Position p = new Position();
        p.setPortfolioId(portfolioId);
        p.setInvestmentId(investmentId);
        p.setPositionDate(DATE);
        p.setQuantity(new BigDecimal(qty));
        p.setCostBasis(new BigDecimal(costBasis));
        p.setMarketValue(new BigDecimal(marketValue));
        p.setPreviousValue(new BigDecimal(previousValue));
        p.setCurrencyCode("USD");
        p.setStatus(status);
        p.setDescription(description);
        p.setLastMaintDate(LocalDateTime.of(DATE, LocalTime.NOON));
        p.setLastMaintUser("TEST");
        return p;
    }

    private static Transaction txn(String id, TransactionType type, String amount) {
        Transaction t = new Transaction();
        t.setTransactionId(id);
        t.setPortfolioId("P0000001");
        t.setTransactionDate(DATE);
        t.setTransactionTime(LocalTime.NOON);
        t.setInvestmentId("INV0000001");
        t.setTransactionType(type);
        t.setQuantity(BigDecimal.ONE);
        t.setPrice(BigDecimal.ONE);
        t.setAmount(new BigDecimal(amount));
        t.setCurrencyCode("USD");
        t.setStatus(TransactionStatus.DONE);
        t.setProcessDate(LocalDateTime.of(DATE, LocalTime.NOON));
        t.setProcessUser("TEST");
        return t;
    }
}
