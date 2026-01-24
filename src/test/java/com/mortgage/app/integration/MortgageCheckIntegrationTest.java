package com.mortgage.app.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mortgage.app.dto.MortgageCheckRequest;
import com.mortgage.app.dto.MortgageCheckResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for mortgage check functionality
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MortgageCheckIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should process mortgage check and return applicationId, feasible, and monthlyCosts")
    void shouldProcessMortgageCheckEndToEnd() throws Exception {
        // Given
        MortgageCheckRequest request = MortgageCheckRequest.builder()
                .email("integration@test.com")
                .income(new BigDecimal("75000"))
                .loanAmount(new BigDecimal("200000"))
                .homeValue(new BigDecimal("250000"))
                .maturityPeriod(20)
                .build();

        // When & Then
        String responseContent = mockMvc.perform(post("/api/mortgage-check")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").exists())
                .andExpect(jsonPath("$.feasible").exists())
                .andExpect(jsonPath("$.monthlyCosts").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        MortgageCheckResponse response = objectMapper.readValue(responseContent, MortgageCheckResponse.class);
        assertThat(response.getApplicationId()).isNotBlank();
        assertThat(response.getMonthlyCosts()).isNotNull();
    }

    @Test
    @DisplayName("Should create and then retrieve mortgage application status by applicationId")
    void shouldRetrieveApplicationStatusAfterCreation() throws Exception {
        // Given - Create an application first
        MortgageCheckRequest request = MortgageCheckRequest.builder()
                .email("status@test.com")
                .income(new BigDecimal("80000"))
                .loanAmount(new BigDecimal("180000"))
                .homeValue(new BigDecimal("230000"))
                .maturityPeriod(15)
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
        assertThat(applicationId).isNotBlank();

        // When & Then - Retrieve the status
        mockMvc.perform(get("/api/applications/{applicationId}", applicationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applicationId").value(applicationId))
                .andExpect(jsonPath("$.feasible").exists())
                .andExpect(jsonPath("$.monthlyCosts").exists());
    }
}
