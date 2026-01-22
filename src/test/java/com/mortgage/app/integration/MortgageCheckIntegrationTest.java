package com.mortgage.app.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mortgage.app.dto.MortgageCheckRequest;
import com.mortgage.app.dto.MortgageCheckResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for mortgage check functionality
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
class MortgageCheckIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldProcessMortgageCheckEndToEnd() throws Exception {
        // Given
        MortgageCheckRequest request = MortgageCheckRequest.builder()
                .email("integration@test.com")
                .income(new BigDecimal("75000"))
                .loanAmount(new BigDecimal("200000"))
                .homeValue(new BigDecimal("250000"))
                .build();

        // When & Then
        mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").exists())
                .andExpect(jsonPath("$.isFeasible").exists())
                .andExpect(jsonPath("$.monthlyCosts").exists());
    }

    @Test
    void shouldRetrieveApplicationStatusAfterCreation() throws Exception {
        // Given - Create an application first
        MortgageCheckRequest request = MortgageCheckRequest.builder()
                .email("status@test.com")
                .income(new BigDecimal("80000"))
                .loanAmount(new BigDecimal("180000"))
                .homeValue(new BigDecimal("230000"))
                .build();

        String responseContent = mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        MortgageCheckResponse response = objectMapper.readValue(responseContent, MortgageCheckResponse.class);
        String applicationId = response.getApplicationId();

        // When & Then - Retrieve the status
        mockMvc.perform(get("/api/applications/{applicationId}", applicationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").value(applicationId))
                .andExpect(jsonPath("$.isFeasible").exists())
                .andExpect(jsonPath("$.monthlyCosts").exists());
    }

    @Test
    void shouldEnforceRateLimitingRules() throws Exception {
        // Given
        MortgageCheckRequest request = MortgageCheckRequest.builder()
                .email("ratelimit@test.com")
                .income(new BigDecimal("70000"))
                .loanAmount(new BigDecimal("190000"))
                .homeValue(new BigDecimal("240000"))
                .build();

        // When - Submit multiple requests
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/mortgage-check")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());
        }

        // Then - Fourth request should be rate limited
        mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isTooManyRequests());
    }
}
