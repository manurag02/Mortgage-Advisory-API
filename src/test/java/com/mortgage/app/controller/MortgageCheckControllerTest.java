package com.mortgage.app.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mortgage.app.dto.MortgageCheckRequest;
import com.mortgage.app.dto.MortgageCheckResponse;
import com.mortgage.app.exception.ApplicationNotFoundException;
import com.mortgage.app.exception.TooManyApplicationsException;
import com.mortgage.app.service.MortgageCheckService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Unit tests for MortgageCheckController
 */
@WebMvcTest(MortgageCheckController.class)
class MortgageCheckControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private MortgageCheckService mortgageCheckService;

    @Test
    void shouldProcessMortgageCheckWhenValidRequest() throws Exception {
        // Given
        MortgageCheckRequest request = MortgageCheckRequest.builder()
                .email("test@example.com")
                .income(new BigDecimal("75000"))
                .loanAmount(new BigDecimal("200000"))
                .homeValue(new BigDecimal("250000"))
                .build();

        MortgageCheckResponse response = MortgageCheckResponse.builder()
                .applicationId("MTG2401011234")
                .isFeasible(true)
                .monthlyCosts(new BigDecimal("1200.50"))
                .build();

        when(mortgageCheckService.assessEligibility(any(MortgageCheckRequest.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").value("MTG2401011234"))
                .andExpect(jsonPath("$.isFeasible").value(true))
                .andExpect(jsonPath("$.monthlyCosts").value(1200.50));
    }

    @Test
    void shouldReturnBadRequestWhenMissingRequiredFields() throws Exception {
        // Given
        MortgageCheckRequest invalidRequest = MortgageCheckRequest.builder()
                .income(new BigDecimal("75000"))
                .build();

        // When & Then
        mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnTooManyRequestsWhenRateLimitExceeded() throws Exception {
        // Given
        MortgageCheckRequest request = MortgageCheckRequest.builder()
                .email("test@example.com")
                .income(new BigDecimal("75000"))
                .loanAmount(new BigDecimal("200000"))
                .homeValue(new BigDecimal("250000"))
                .build();

        when(mortgageCheckService.assessEligibility(any(MortgageCheckRequest.class)))
                .thenThrow(new TooManyApplicationsException("Daily application limit exceeded"));

        // When & Then
        mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    void shouldReturnApplicationStatusWhenValidId() throws Exception {
        // Given
        String applicationId = "MTG2401011234";
        MortgageCheckResponse response = MortgageCheckResponse.builder()
                .applicationId(applicationId)
                .isFeasible(true)
                .monthlyCosts(new BigDecimal("1200.50"))
                .build();

        when(mortgageCheckService.getApplicationStatus(applicationId))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/applications/{applicationId}", applicationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").value(applicationId))
                .andExpect(jsonPath("$.isFeasible").value(true));
    }

    @Test
    void shouldReturnNotFoundWhenInvalidApplicationId() throws Exception {
        // Given
        String invalidId = "INVALID123";
        when(mortgageCheckService.getApplicationStatus(invalidId))
                .thenThrow(new ApplicationNotFoundException("Application not found: " + invalidId));

        // When & Then
        mockMvc.perform(get("/api/applications/{applicationId}", invalidId))
                .andExpect(status().isNotFound());
    }
}
