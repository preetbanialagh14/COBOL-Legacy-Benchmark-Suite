package com.portfolio.inquiry.service;

import com.portfolio.inquiry.dto.PortfolioPositionResponse;
import com.portfolio.inquiry.exception.PositionNotFoundException;
import com.portfolio.inquiry.model.PositionRecord;
import com.portfolio.inquiry.repository.PositionRepository;
import com.portfolio.inquiry.testdata.TestDataGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PortfolioPositionServiceTest {

    private PositionRepository repo;
    private PortfolioPositionService service;
    private TestDataGenerator gen;

    @BeforeEach
    void setUp() {
        repo = mock(PositionRepository.class);
        service = new PortfolioPositionService(repo);
        gen = new TestDataGenerator();
    }

    @Test
    void successfulLookupReturnsPopulatedResponse() {
        PositionRecord record = gen.portfolio("ACC1234567");
        when(repo.findByAccountNoOrderByPositionDateDesc("ACC1234567"))
            .thenReturn(List.of(record));

        PortfolioPositionResponse response = service.getPosition("ACC1234567");

        assertThat(response.responseCode()).isEqualTo(0);
        assertThat(response.positions()).hasSize(1);
        assertThat(response.positions().get(0).fundId()).isEqualTo(record.getInvestmentId());
        assertThat(response.positions().get(0).units()).isEqualTo(record.getQuantity());
    }

    @Test
    void missingPositionThrowsPositionNotFound() {
        when(repo.findByAccountNoOrderByPositionDateDesc("NOPE"))
            .thenReturn(Collections.emptyList());

        assertThatThrownBy(() -> service.getPosition("NOPE"))
            .isInstanceOf(PositionNotFoundException.class)
            .hasMessage("Position not found for account");
    }

    @Test
    void repositoryFailureBubblesUp() {
        when(repo.findByAccountNoOrderByPositionDateDesc("BOOM"))
            .thenThrow(new DataAccessResourceFailureException("DB down"));

        assertThatThrownBy(() -> service.getPosition("BOOM"))
            .isInstanceOf(DataAccessResourceFailureException.class);
    }
}
