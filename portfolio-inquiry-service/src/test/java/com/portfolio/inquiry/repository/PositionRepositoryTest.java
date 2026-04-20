package com.portfolio.inquiry.repository;

import com.portfolio.inquiry.model.entity.InvestmentPosition;
import com.portfolio.inquiry.model.entity.InvestmentPositionId;
import com.portfolio.inquiry.model.entity.PortfolioMaster;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class PositionRepositoryTest {

    @Autowired
    private PortfolioRepository portfolioRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Test
    void findsPositionsByPortfolioId() {
        PortfolioMaster pm = newPortfolio("PORT0001");
        portfolioRepository.save(pm);

        positionRepository.save(position("PORT0001", "INV0000001", LocalDate.of(2024, 6, 1)));
        positionRepository.save(position("PORT0001", "INV0000002", LocalDate.of(2024, 6, 1)));

        List<InvestmentPosition> results = positionRepository.findByPortfolioId("PORT0001");
        assertThat(results).hasSize(2);
    }

    @Test
    void compositeKeyLookupWorks() {
        portfolioRepository.save(newPortfolio("PORT0002"));
        positionRepository.save(position("PORT0002", "INV0000009", LocalDate.of(2024, 6, 1)));

        InvestmentPositionId id = new InvestmentPositionId("PORT0002", "INV0000009",
                LocalDate.of(2024, 6, 1));
        Optional<InvestmentPosition> found = positionRepository.findById(id);
        assertThat(found).isPresent();
        assertThat(found.get().getQuantity()).isEqualByComparingTo(new BigDecimal("100.5000"));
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

    private InvestmentPosition position(String portfolioId, String investmentId, LocalDate date) {
        InvestmentPosition p = new InvestmentPosition();
        p.setPortfolioId(portfolioId);
        p.setInvestmentId(investmentId);
        p.setPositionDate(date);
        p.setQuantity(new BigDecimal("100.5000"));
        p.setCostBasis(new BigDecimal("12500.75"));
        p.setMarketValue(new BigDecimal("13000.00"));
        p.setCurrencyCode("USD");
        p.setPosStatus("A");
        p.setLastMaintDate(LocalDateTime.of(2024, 6, 1, 12, 0));
        p.setLastMaintUser("TESTUSER");
        return p;
    }
}
