package com.portfolio.inquiry.service;

import com.portfolio.inquiry.dto.TransactionHistoryResponse;
import com.portfolio.inquiry.model.TransactionHistory;
import com.portfolio.inquiry.repository.TransactionHistoryRepository;
import com.portfolio.inquiry.testdata.TestDataGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.TransientDataAccessResourceException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TransactionHistoryServiceTest {

    private TransactionHistoryRepository repo;
    private TransactionHistoryService service;
    private TestDataGenerator gen;

    @BeforeEach
    void setUp() {
        repo = mock(TransactionHistoryRepository.class);
        service = new TransactionHistoryService(repo);
        gen = new TestDataGenerator();
    }

    @Test
    void paginatedHistoryMapsAllFields() {
        List<TransactionHistory> rows = gen.generateTransactions(
            TestDataGenerator.TestType.TRANSACTN, 10, "ACC1234567", "PRT0000001");
        Page<TransactionHistory> page = new PageImpl<>(rows, Pageable.ofSize(10), 42);
        when(repo.findByAccountNoOrderByTransDateDesc(eq("ACC1234567"), any(Pageable.class)))
            .thenReturn(page);

        TransactionHistoryResponse response = service.getHistory("ACC1234567", 0, 10);

        assertThat(response.responseCode()).isEqualTo(0);
        assertThat(response.history()).hasSize(10);
        assertThat(response.totalElements()).isEqualTo(42);
        assertThat(response.size()).isEqualTo(10);
        assertThat(response.history().get(0).transType()).isIn("BU", "SL");
    }

    @Test
    void emptyHistoryReturnsEmptyList() {
        when(repo.findByAccountNoOrderByTransDateDesc(eq("EMPTY"), any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(), Pageable.ofSize(10), 0));

        TransactionHistoryResponse response = service.getHistory("EMPTY", 0, 10);

        assertThat(response.history()).isEmpty();
        assertThat(response.totalElements()).isZero();
    }

    @Test
    void dbFailureBubblesUpForResilience4jRetry() {
        when(repo.findByAccountNoOrderByTransDateDesc(eq("BOOM"), any(Pageable.class)))
            .thenThrow(new TransientDataAccessResourceException("transient"));

        assertThatThrownBy(() -> service.getHistory("BOOM", 0, 10))
            .isInstanceOf(TransientDataAccessResourceException.class);
    }

    @Test
    void defaultPageSizeIsTenMatchingCobolOccurs10Times() {
        assertThat(TransactionHistoryService.DEFAULT_PAGE_SIZE).isEqualTo(10);
    }
}
