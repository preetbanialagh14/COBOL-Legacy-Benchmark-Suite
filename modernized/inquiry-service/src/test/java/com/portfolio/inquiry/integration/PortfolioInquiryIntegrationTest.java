package com.portfolio.inquiry.integration;

import com.portfolio.inquiry.model.PositionRecord;
import com.portfolio.inquiry.repository.AuthRepository;
import com.portfolio.inquiry.repository.PositionRepository;
import com.portfolio.inquiry.model.AuthRecord;
import com.portfolio.inquiry.testdata.TestDataGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers
class PortfolioInquiryIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void overrideDriver(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.driver-class-name",
            () -> "org.postgresql.Driver");
    }

    @LocalServerPort
    int port;

    @Autowired
    PositionRepository positionRepository;

    @Autowired
    AuthRepository authRepository;

    private final RestTemplate rest = new RestTemplate();

    @BeforeEach
    void seed() {
        positionRepository.deleteAll();
        authRepository.deleteAll();
        TestDataGenerator gen = new TestDataGenerator(1L);
        PositionRecord p = gen.portfolio("ACC1234567");
        positionRepository.save(p);

        AuthRecord grant = new AuthRecord("ANONYMOUS", "INQPORT", "READ");
        authRepository.save(grant);
    }

    @Test
    void portfolioInquiryEndToEnd() {
        ResponseEntity<String> resp = rest.getForEntity(
            "http://localhost:" + port + "/api/v1/inquiry/portfolio/ACC1234567", String.class);
        assertThat(resp.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(resp.getBody()).contains("ACC1234567");
        assertThat(resp.getBody()).contains("responseCode\":0");
        // POSMAP BMS map defines: Account, Fund ID, Fund Name, Units, Cost Basis, Market Value
        assertThat(resp.getBody()).contains("fundId");
        assertThat(resp.getBody()).contains("costBasis");
        assertThat(resp.getBody()).contains("marketValue");
    }
}
