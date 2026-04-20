package com.portfolio.inquiry.integration;

import com.portfolio.inquiry.model.dto.PositionResponse;
import com.portfolio.inquiry.model.dto.TransactionResponse;
import com.portfolio.inquiry.model.entity.InvestmentPosition;
import com.portfolio.inquiry.model.entity.PortfolioMaster;
import com.portfolio.inquiry.model.entity.TransactionHistory;
import com.portfolio.inquiry.repository.PortfolioRepository;
import com.portfolio.inquiry.repository.PositionRepository;
import com.portfolio.inquiry.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class InquiryIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PortfolioRepository portfolioRepository;

    @Autowired
    private PositionRepository positionRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void seed() {
        transactionRepository.deleteAll();
        positionRepository.deleteAll();
        portfolioRepository.deleteAll();

        PortfolioMaster pm = new PortfolioMaster();
        pm.setPortfolioId("PORT0001");
        pm.setAccountType("IN");
        pm.setBranchId("01");
        pm.setClientId("CLI0000001");
        pm.setPortfolioName("Test portfolio");
        pm.setCurrencyCode("USD");
        pm.setRiskLevel("M");
        pm.setStatus("A");
        pm.setOpenDate(LocalDate.of(2024, 1, 1));
        pm.setLastMaintDate(LocalDateTime.of(2024, 1, 1, 12, 0));
        pm.setLastMaintUser("TESTUSER");
        portfolioRepository.save(pm);

        InvestmentPosition p = new InvestmentPosition();
        p.setPortfolioId("PORT0001");
        p.setInvestmentId("INV0000001");
        p.setPositionDate(LocalDate.of(2024, 6, 1));
        p.setQuantity(new BigDecimal("100.5000"));
        p.setCostBasis(new BigDecimal("12500.75"));
        p.setMarketValue(new BigDecimal("13000.00"));
        p.setCurrencyCode("USD");
        p.setPosStatus("A");
        p.setLastMaintDate(LocalDateTime.of(2024, 6, 1, 12, 0));
        p.setLastMaintUser("TESTUSER");
        positionRepository.save(p);

        for (int i = 0; i < 12; i++) {
            TransactionHistory t = new TransactionHistory();
            t.setTransactionId(String.format("TX%018d", i));
            t.setPortfolioId("PORT0001");
            t.setTransactionDate(LocalDate.of(2024, 6, 1).plusDays(i));
            t.setTransactionTime(LocalTime.of(9, i % 60));
            t.setInvestmentId("INV0000001");
            t.setTransactionType("BU");
            t.setQuantity(new BigDecimal("25.0000"));
            t.setPrice(new BigDecimal("150.2500"));
            t.setAmount(new BigDecimal("3756.25"));
            t.setCurrencyCode("USD");
            t.setStatus("D");
            t.setProcessDate(LocalDateTime.of(2024, 6, 1, 12, 0));
            t.setProcessUser("TESTUSER");
            transactionRepository.save(t);
        }
    }

    @Test
    void positionsEndpointReturnsSeededData() {
        ResponseEntity<List<PositionResponse>> resp = restTemplate.exchange(
                "/api/v1/portfolios/PORT0001/positions",
                org.springframework.http.HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                });

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resp.getBody()).hasSize(1);
        assertThat(resp.getBody().get(0).portfolioId()).isEqualTo("PORT0001");
    }

    @Test
    void transactionsEndpointPaginatesWithDefaultTen() {
        ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(
                "/api/v1/portfolios/PORT0001/transactions",
                org.springframework.http.HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                });

        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.OK);
        Map<String, Object> body = resp.getBody();
        assertThat(body).isNotNull();
        List<?> content = (List<?>) body.get("content");
        assertThat(content).hasSize(10);
        assertThat(body.get("totalElements")).isEqualTo(12);
    }

    @Test
    void unknownPortfolioReturns404() {
        ResponseEntity<Map<String, Object>> resp = restTemplate.exchange(
                "/api/v1/portfolios/MISS0001/positions",
                org.springframework.http.HttpMethod.GET,
                null,
                new ParameterizedTypeReference<>() {
                });
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(resp.getBody()).isNotNull();
        assertThat(resp.getBody().get("traceId")).isNotNull();
    }
}
