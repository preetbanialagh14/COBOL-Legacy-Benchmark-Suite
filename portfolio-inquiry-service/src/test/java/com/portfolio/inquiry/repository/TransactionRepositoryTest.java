package com.portfolio.inquiry.repository;

import com.portfolio.inquiry.model.entity.PortfolioMaster;
import com.portfolio.inquiry.model.entity.TransactionHistory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class TransactionRepositoryTest {

    @Autowired
    private PortfolioRepository portfolioRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Test
    void orderedDescByDateAndLimitedByPageSize() {
        portfolioRepository.save(newPortfolio("PORT0001"));

        List<TransactionHistory> seed = List.of(
                tx("TX00000000000000000A", LocalDate.of(2024, 6, 1), "BU", "D"),
                tx("TX00000000000000000B", LocalDate.of(2024, 6, 5), "SL", "P"),
                tx("TX00000000000000000C", LocalDate.of(2024, 6, 3), "TR", "F"),
                tx("TX00000000000000000D", LocalDate.of(2024, 6, 7), "FE", "R")
        );
        transactionRepository.saveAll(seed);

        Page<TransactionHistory> page = transactionRepository
                .findByPortfolioIdOrderByTransactionDateDescTransactionTimeDesc(
                        "PORT0001", PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(4);
        assertThat(page.getContent().get(0).getTransactionDate()).isEqualTo(LocalDate.of(2024, 6, 7));
        assertThat(page.getContent().get(3).getTransactionDate()).isEqualTo(LocalDate.of(2024, 6, 1));
        assertThat(page.getContent())
                .extracting(t -> t.getTransactionType().trim())
                .containsExactly("FE", "SL", "TR", "BU");
    }

    @Test
    void pageSizeOfTenMatchesOriginalCursorFetch() {
        portfolioRepository.save(newPortfolio("PORT0002"));
        for (int i = 0; i < 15; i++) {
            transactionRepository.save(tx2("PORT0002",
                    String.format("TX%018d", i),
                    LocalDate.of(2024, 6, 1).plusDays(i)));
        }

        Page<TransactionHistory> page = transactionRepository
                .findByPortfolioIdOrderByTransactionDateDescTransactionTimeDesc(
                        "PORT0002", PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(15);
    }

    private PortfolioMaster newPortfolio(String id) {
        PortfolioMaster pm = new PortfolioMaster();
        pm.setPortfolioId(id);
        pm.setAccountType("IN");
        pm.setBranchId("01");
        pm.setClientId("CLI0000001");
        pm.setPortfolioName("Test portfolio " + id);
        pm.setCurrencyCode("USD");
        pm.setRiskLevel("M");
        pm.setStatus("A");
        pm.setOpenDate(LocalDate.of(2024, 1, 1));
        pm.setLastMaintDate(LocalDateTime.of(2024, 1, 1, 12, 0));
        pm.setLastMaintUser("TESTUSER");
        return pm;
    }

    private TransactionHistory tx(String transactionId, LocalDate date, String type, String status) {
        TransactionHistory t = new TransactionHistory();
        t.setTransactionId(transactionId);
        t.setPortfolioId("PORT0001");
        t.setTransactionDate(date);
        t.setTransactionTime(LocalTime.of(12, 0));
        t.setInvestmentId("INV0000001");
        t.setTransactionType(type);
        t.setQuantity(new BigDecimal("25.0000"));
        t.setPrice(new BigDecimal("150.2500"));
        t.setAmount(new BigDecimal("3756.25"));
        t.setCurrencyCode("USD");
        t.setStatus(status);
        t.setProcessDate(LocalDateTime.of(2024, 6, 1, 12, 0));
        t.setProcessUser("TESTUSER");
        return t;
    }

    private TransactionHistory tx2(String portfolioId, String transactionId, LocalDate date) {
        TransactionHistory t = tx(transactionId, date, "BU", "D");
        t.setPortfolioId(portfolioId);
        return t;
    }
}
