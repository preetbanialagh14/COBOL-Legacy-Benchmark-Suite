package com.portfolio.reporting.service;

import com.portfolio.reporting.dto.PositionReport;
import com.portfolio.reporting.model.PositionRecord;
import com.portfolio.reporting.model.TransactionRecord;
import com.portfolio.reporting.model.TransactionRecord.TransactionStatus;
import com.portfolio.reporting.model.TransactionRecord.TransactionType;
import com.portfolio.reporting.repository.PositionRepository;
import com.portfolio.reporting.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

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
    void changePercent_matchesCobolFormula() {
        // (110 - 100) / 100 * 100 = 10.00
        BigDecimal result = service.calculateChangePercent(new BigDecimal("110"), new BigDecimal("100"));
        assertThat(result).isEqualByComparingTo("10.00");
    }

    @Test
    void changePercent_handlesNegativeChange() {
        BigDecimal result = service.calculateChangePercent(new BigDecimal("80"), new BigDecimal("100"));
        assertThat(result).isEqualByComparingTo("-20.00");
    }

    @Test
    void changePercent_returnsNull_whenPreviousIsZero() {
        assertThat(service.calculateChangePercent(new BigDecimal("50"), BigDecimal.ZERO)).isNull();
    }

    @Test
    void changePercent_returnsNull_whenPreviousIsMissing() {
        assertThat(service.calculateChangePercent(new BigDecimal("50"), null)).isNull();
    }

    @Test
    void summarizeTransactions_groupsByType() {
        PositionReport.TransactionSummary s = service.summarizeTransactions(List.of(
                tx(TransactionType.BUY, "100.00"),
                tx(TransactionType.BUY, "50.00"),
                tx(TransactionType.SELL, "75.00"),
                tx(TransactionType.FEE, "5.00"),
                tx(TransactionType.TRANSFER, "20.00")
        ));
        assertThat(s.totalTransactions()).isEqualTo(5);
        assertThat(s.buyCount()).isEqualTo(2);
        assertThat(s.sellCount()).isEqualTo(1);
        assertThat(s.feeCount()).isEqualTo(1);
        assertThat(s.transferCount()).isEqualTo(1);
        assertThat(s.buyAmount()).isEqualByComparingTo("150.00");
        assertThat(s.sellAmount()).isEqualByComparingTo("75.00");
    }

    @Test
    void generateDailyPositionReport_flagsMissingMarketValueAsException() {
        LocalDate d = LocalDate.of(2024, 4, 9);
        PositionRecord p = position("PF00001", "INV0000001", d, "100.0000", "1000.00", "0.00");
        when(positionRepository.findAllByPositionDate(eq(d))).thenReturn(List.of(p));
        when(positionRepository.findMostRecentPreviousMarketValue(any(), any(), any()))
                .thenReturn(Optional.empty());
        when(transactionRepository.findByTransactionDate(eq(d))).thenReturn(List.of());

        PositionReport report = service.generateDailyPositionReport(d);
        assertThat(report.exceptions()).hasSize(1);
        assertThat(report.exceptions().get(0).reason()).containsIgnoringCase("market value");
        assertThat(report.metrics().totalPositions()).isEqualTo(1);
    }

    @Test
    void generateDailyPositionReport_computesChangePercentAgainstPrevious() {
        LocalDate d = LocalDate.of(2024, 4, 9);
        PositionRecord p = position("PF00001", "INV0000001", d, "10.0000", "100.00", "120.00");
        when(positionRepository.findAllByPositionDate(eq(d))).thenReturn(List.of(p));
        when(positionRepository.findMostRecentPreviousMarketValue(eq("PF00001"), eq("INV0000001"), eq(d)))
                .thenReturn(Optional.of(new BigDecimal("100.00")));
        when(transactionRepository.findByTransactionDate(eq(d))).thenReturn(List.of());

        PositionReport report = service.generateDailyPositionReport(d);
        assertThat(report.positions()).hasSize(1);
        assertThat(report.positions().get(0).changePercent()).isEqualByComparingTo("20.00");
    }

    private PositionRecord position(String portfolio, String inv, LocalDate d,
                                     String qty, String cost, String market) {
        PositionRecord p = new PositionRecord();
        p.setId(new PositionRecord.PositionKey(portfolio, d, inv));
        p.setQuantity(new BigDecimal(qty));
        p.setCostBasis(new BigDecimal(cost));
        p.setMarketValue(new BigDecimal(market));
        p.setCurrency("USD");
        p.setStatus("A");
        return p;
    }

    private TransactionRecord tx(TransactionType type, String amount) {
        TransactionRecord t = new TransactionRecord();
        t.setType(type);
        t.setAmount(new BigDecimal(amount));
        t.setStatus(TransactionStatus.DONE);
        return t;
    }

    @SuppressWarnings("unused")
    private Optional<BigDecimal> opt() { return Optional.empty(); }
}
