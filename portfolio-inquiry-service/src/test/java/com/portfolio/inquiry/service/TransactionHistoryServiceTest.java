package com.portfolio.inquiry.service;

import com.portfolio.inquiry.exception.PortfolioNotFoundException;
import com.portfolio.inquiry.model.dto.TransactionResponse;
import com.portfolio.inquiry.model.entity.TransactionHistory;
import com.portfolio.inquiry.repository.PortfolioRepository;
import com.portfolio.inquiry.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionHistoryServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private PortfolioRepository portfolioRepository;

    @InjectMocks
    private TransactionHistoryService service;

    @Test
    void defaultPageSizeIsTenToMatchOriginalCursorFetch() {
        String id = "PORT0001";
        when(portfolioRepository.existsById(eq(id))).thenReturn(true);
        when(transactionRepository
                .findByPortfolioIdOrderByTransactionDateDescTransactionTimeDesc(eq(id), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of()));

        service.getTransactionHistory(id, 0, 0);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(transactionRepository)
                .findByPortfolioIdOrderByTransactionDateDescTransactionTimeDesc(eq(id), captor.capture());
        assertThat(captor.getValue().getPageSize()).isEqualTo(TransactionHistoryService.DEFAULT_PAGE_SIZE);
    }

    @Test
    void returnsMappedTransactions() {
        String id = "PORT0001";
        when(portfolioRepository.existsById(eq(id))).thenReturn(true);
        when(transactionRepository
                .findByPortfolioIdOrderByTransactionDateDescTransactionTimeDesc(eq(id), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(sampleTransaction(id))));

        Page<TransactionResponse> result = service.getTransactionHistory(id, 0, 10);

        assertThat(result.getContent()).hasSize(1);
        TransactionResponse tr = result.getContent().get(0);
        assertThat(tr.quantity()).isEqualByComparingTo(new BigDecimal("25.0000"));
        assertThat(tr.price()).isEqualByComparingTo(new BigDecimal("150.2500"));
        assertThat(tr.amount()).isEqualByComparingTo(new BigDecimal("3756.25"));
    }

    @Test
    void throwsWhenPortfolioMissing() {
        when(portfolioRepository.existsById(eq("NONE0001"))).thenReturn(false);

        assertThatThrownBy(() -> service.getTransactionHistory("NONE0001", 0, 10))
                .isInstanceOf(PortfolioNotFoundException.class);
    }

    @Test
    void emptyResultReturnsEmptyPage() {
        String id = "PORT0001";
        when(portfolioRepository.existsById(eq(id))).thenReturn(true);
        when(transactionRepository
                .findByPortfolioIdOrderByTransactionDateDescTransactionTimeDesc(eq(id), any(Pageable.class)))
                .thenReturn(Page.empty());

        assertThat(service.getTransactionHistory(id, 0, 10).getContent()).isEmpty();
    }

    private TransactionHistory sampleTransaction(String portfolioId) {
        TransactionHistory t = new TransactionHistory();
        t.setTransactionId("20240601120000000001");
        t.setPortfolioId(portfolioId);
        t.setTransactionDate(LocalDate.of(2024, 6, 1));
        t.setTransactionTime(LocalTime.of(12, 0));
        t.setInvestmentId("INV0000001");
        t.setTransactionType("BU");
        t.setQuantity(new BigDecimal("25.0000"));
        t.setPrice(new BigDecimal("150.2500"));
        t.setAmount(new BigDecimal("3756.25"));
        t.setCurrencyCode("USD");
        t.setStatus("D");
        t.setProcessDate(LocalDateTime.of(2024, 6, 1, 12, 0));
        t.setProcessUser("TESTUSER");
        return t;
    }
}
