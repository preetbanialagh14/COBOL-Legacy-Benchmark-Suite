package com.portfolio.inquiry.controller;

import com.portfolio.inquiry.config.SecurityConfig;
import com.portfolio.inquiry.exception.GlobalExceptionHandler;
import com.portfolio.inquiry.exception.PortfolioNotFoundException;
import com.portfolio.inquiry.model.dto.PositionResponse;
import com.portfolio.inquiry.model.dto.TransactionResponse;
import com.portfolio.inquiry.service.PortfolioService;
import com.portfolio.inquiry.service.PositionService;
import com.portfolio.inquiry.service.TransactionHistoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PortfolioInquiryController.class)
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
@ActiveProfiles("test")
class PortfolioInquiryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PositionService positionService;

    @MockBean
    private TransactionHistoryService transactionHistoryService;

    @MockBean
    private PortfolioService portfolioService;

    @Test
    void getPositionsReturns200() throws Exception {
        when(positionService.getPositions(eq("PORT0001"))).thenReturn(List.of(
                new PositionResponse(
                        "PORT0001", "INV0000001", LocalDate.of(2024, 6, 1),
                        new BigDecimal("100.5000"), new BigDecimal("12500.75"),
                        new BigDecimal("13000.00"), "USD", "A")
        ));

        mockMvc.perform(get("/api/v1/portfolios/PORT0001/positions").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].portfolioId").value("PORT0001"))
                .andExpect(jsonPath("$[0].quantity").value(100.5))
                .andExpect(jsonPath("$[0].marketValue").value(13000.00));
    }

    @Test
    void getPositionsReturns404WhenNotFound() throws Exception {
        when(positionService.getPositions(eq("MISS0001")))
                .thenThrow(new PortfolioNotFoundException("MISS0001"));

        mockMvc.perform(get("/api/v1/portfolios/MISS0001/positions"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.traceId").exists());
    }

    @Test
    void getTransactionsReturns200WithPagination() throws Exception {
        when(transactionHistoryService.getTransactionHistory(eq("PORT0001"), anyInt(), anyInt()))
                .thenReturn(new PageImpl<>(List.of(
                        new TransactionResponse(
                                "20240601120000000001", "PORT0001",
                                LocalDate.of(2024, 6, 1), LocalTime.of(12, 0),
                                "INV0000001", "BU",
                                new BigDecimal("25.0000"),
                                new BigDecimal("150.2500"),
                                new BigDecimal("3756.25"),
                                "USD", "D")
                )));

        mockMvc.perform(get("/api/v1/portfolios/PORT0001/transactions").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].transactionType").value("BU"))
                .andExpect(jsonPath("$.content[0].amount").value(3756.25));
    }

    @Test
    void getTransactionsReturns404WhenNotFound() throws Exception {
        when(transactionHistoryService.getTransactionHistory(eq("MISS0001"), anyInt(), anyInt()))
                .thenThrow(new PortfolioNotFoundException("MISS0001"));

        mockMvc.perform(get("/api/v1/portfolios/MISS0001/transactions"))
                .andExpect(status().isNotFound());
    }
}
