package com.portfolio.inquiry.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.inquiry.model.AuthRecord;
import com.portfolio.inquiry.repository.AuthRepository;
import com.portfolio.inquiry.repository.TransactionHistoryRepository;
import com.portfolio.inquiry.testdata.TestDataGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Testcontainers
class HistoryInquiryIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @LocalServerPort
    int port;

    @Autowired
    TransactionHistoryRepository repo;

    @Autowired
    AuthRepository authRepository;

    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void seed() {
        repo.deleteAll();
        authRepository.deleteAll();
        TestDataGenerator gen = new TestDataGenerator(7L);
        var rows = gen.generateTransactions(
            TestDataGenerator.TestType.TRANSACTN, 25, "ACC1234567", "PRT0000001");
        repo.saveAll(rows);
        authRepository.save(new AuthRecord("ANONYMOUS", "INQHIST", "READ"));
    }

    @Test
    void historyInquiryReturnsTenRowsAndOrdersDesc() throws Exception {
        String url = "http://localhost:" + port
            + "/api/v1/inquiry/history/ACC1234567?page=0&size=10";
        String body = rest.getForObject(url, String.class);
        JsonNode node = mapper.readTree(body);

        assertThat(node.get("size").asInt()).isEqualTo(10);
        assertThat(node.get("totalElements").asLong()).isEqualTo(25L);
        assertThat(node.get("history")).hasSize(10);

        // Matches the BMS HISMAP contract (src/maps/INQSET.bms lines 53-85).
        JsonNode first = node.get("history").get(0);
        assertThat(first.has("transDate")).isTrue();
        assertThat(first.has("transType")).isTrue();
        assertThat(first.has("transUnits")).isTrue();
        assertThat(first.has("transPrice")).isTrue();
        assertThat(first.has("transAmount")).isTrue();

        // Verify ORDER BY TRANS_DATE DESC (INQHIST.cbl line 134).
        List<LocalDate> dates = node.get("history").findValues("transDate").stream()
            .map(n -> LocalDate.parse(n.asText())).toList();
        for (int i = 1; i < dates.size(); i++) {
            assertThat(dates.get(i)).isBeforeOrEqualTo(dates.get(i - 1));
        }
    }

    @Test
    void historyInquiryPaginatesAcrossPages() throws Exception {
        String url = "http://localhost:" + port
            + "/api/v1/inquiry/history/ACC1234567?page=2&size=10";
        String body = rest.getForObject(url, String.class);
        JsonNode node = mapper.readTree(body);

        assertThat(node.get("page").asInt()).isEqualTo(2);
        assertThat(node.get("history")).hasSize(5); // 25 total, page 2 = remainder
    }
}
