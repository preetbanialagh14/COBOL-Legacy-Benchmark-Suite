package com.portfolio.inquiry.service;

import com.portfolio.inquiry.exception.PortfolioNotFoundException;
import com.portfolio.inquiry.model.dto.PositionResponse;
import com.portfolio.inquiry.model.entity.InvestmentPosition;
import com.portfolio.inquiry.repository.PortfolioRepository;
import com.portfolio.inquiry.repository.PositionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PositionServiceTest {

    @Mock
    private PositionRepository positionRepository;

    @Mock
    private PortfolioRepository portfolioRepository;

    @InjectMocks
    private PositionService service;

    @Test
    void returnsPositionsWhenPortfolioExists() {
        String id = "PORT0001";
        when(portfolioRepository.existsById(eq(id))).thenReturn(true);
        when(positionRepository.findByPortfolioId(eq(id))).thenReturn(List.of(samplePosition(id)));

        List<PositionResponse> result = service.getPositions(id);

        assertThat(result).hasSize(1);
        PositionResponse pos = result.get(0);
        assertThat(pos.portfolioId()).isEqualTo(id);
        assertThat(pos.quantity()).isEqualByComparingTo(new BigDecimal("100.5000"));
        assertThat(pos.costBasis()).isEqualByComparingTo(new BigDecimal("12500.75"));
        assertThat(pos.marketValue()).isEqualByComparingTo(new BigDecimal("13000.00"));
    }

    @Test
    void throwsWhenPortfolioMissing() {
        when(portfolioRepository.existsById(eq("BADID001"))).thenReturn(false);

        assertThatThrownBy(() -> service.getPositions("BADID001"))
                .isInstanceOf(PortfolioNotFoundException.class);
        verifyNoInteractions(positionRepository);
    }

    private InvestmentPosition samplePosition(String portfolioId) {
        InvestmentPosition p = new InvestmentPosition();
        p.setPortfolioId(portfolioId);
        p.setInvestmentId("INV0000001");
        p.setPositionDate(LocalDate.of(2024, 6, 1));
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
