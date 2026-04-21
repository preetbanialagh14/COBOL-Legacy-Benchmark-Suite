package com.portfolio.inquiry.controller;

import com.portfolio.inquiry.dto.PortfolioPositionResponse;
import com.portfolio.inquiry.dto.PortfolioPositionResponse.PositionLine;
import com.portfolio.inquiry.dto.TransactionHistoryResponse;
import com.portfolio.inquiry.exception.AuthorizationException;
import com.portfolio.inquiry.exception.PositionNotFoundException;
import com.portfolio.inquiry.repository.ErrorLogRepository;
import com.portfolio.inquiry.security.SecurityService;
import com.portfolio.inquiry.service.PortfolioPositionService;
import com.portfolio.inquiry.service.TransactionHistoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = InquiryController.class)
@AutoConfigureMockMvc(addFilters = false)
@ActiveProfiles("test")
@Import(InquiryControllerTest.Beans.class)
class InquiryControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    PortfolioPositionService portfolioService;
    @MockBean
    TransactionHistoryService historyService;
    @MockBean
    SecurityService securityService;
    @MockBean
    ErrorLogRepository errorLogRepository;

    @TestConfiguration
    static class Beans {
        @Bean
        com.portfolio.inquiry.exception.GlobalExceptionHandler globalExceptionHandler(
            ErrorLogRepository repo) {
            return new com.portfolio.inquiry.exception.GlobalExceptionHandler(repo);
        }
    }

    @Test
    @WithMockUser(username = "USER01")
    void portfolioEndpointReturns200() throws Exception {
        PortfolioPositionResponse body = PortfolioPositionResponse.ok(
            "ACC1234567",
            List.of(new PositionLine(
                "INV0000001", "Fund 1",
                new BigDecimal("100.0000"), new BigDecimal("1000.00"),
                new BigDecimal("1200.00"), "USD", "A", LocalDate.now())),
            "trace-1");
        when(portfolioService.getPosition("ACC1234567")).thenReturn(body);
        doNothing().when(securityService).validateUser(anyString(), any());
        doNothing().when(securityService).checkAuth(anyString(), anyString(), anyString());

        mvc.perform(get("/api/v1/inquiry/portfolio/ACC1234567").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accountNo").value("ACC1234567"))
            .andExpect(jsonPath("$.positions[0].fundId").value("INV0000001"))
            .andExpect(jsonPath("$.responseCode").value(0));
    }

    @Test
    @WithMockUser(username = "USER01")
    void portfolioEndpointReturns404WhenPositionNotFound() throws Exception {
        when(portfolioService.getPosition(eq("MISSING")))
            .thenThrow(new PositionNotFoundException("MISSING"));

        mvc.perform(get("/api/v1/inquiry/portfolio/MISSING"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.program").value("INQPORT"))
            .andExpect(jsonPath("$.message").value(
                org.hamcrest.Matchers.containsString("Position not found for account")));
    }

    @Test
    @WithMockUser(username = "USER01")
    void historyEndpointReturnsPaginatedResults() throws Exception {
        TransactionHistoryResponse body = new TransactionHistoryResponse(
            "ACC1234567",
            List.of(),
            0, 10, 0, 0, 0, null, "trace-2");
        when(historyService.getHistory(eq("ACC1234567"), anyInt(), anyInt())).thenReturn(body);

        mvc.perform(get("/api/v1/inquiry/history/ACC1234567?page=0&size=10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.size").value(10))
            .andExpect(jsonPath("$.page").value(0));
    }

    @Test
    @WithMockUser(username = "USER01")
    void unauthorizedRequestReturns401() throws Exception {
        doThrow(new AuthorizationException(
            "User validation failed", SecurityService.RC_ACCESS_DENIED, true))
            .when(securityService).validateUser(anyString(), any());

        mvc.perform(get("/api/v1/inquiry/portfolio/ACC1234567"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.responseCode").value(SecurityService.RC_ACCESS_DENIED));
    }

    @Test
    @WithMockUser(username = "USER01")
    void forbiddenRequestReturns403() throws Exception {
        doThrow(new AuthorizationException(
            "Access denied", SecurityService.RC_ACCESS_DENIED, false))
            .when(securityService).checkAuth(anyString(), anyString(), anyString());

        mvc.perform(get("/api/v1/inquiry/portfolio/ACC1234567"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.responseCode").value(SecurityService.RC_ACCESS_DENIED));
    }

    @Test
    void healthEndpointReturnsUp() throws Exception {
        mvc.perform(get("/api/v1/inquiry/health"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("UP"));
    }
}
