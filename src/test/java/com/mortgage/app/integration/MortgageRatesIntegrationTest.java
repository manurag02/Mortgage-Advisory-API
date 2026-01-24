package com.mortgage.app.integration;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mortgage.app.dto.MortgageRateResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for mortgage rates endpoint
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class MortgageRatesIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Should return latest mortgage rates as a JSON array with expected fields")
    void shouldReturnLatestMortgageRates() throws Exception {
        String responseContent = mockMvc.perform(get("/api/v1/interest-rates")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<MortgageRateResponse> rates = objectMapper.readValue(responseContent, new TypeReference<List<MortgageRateResponse>>(){});
        assertThat(rates).isNotNull();
        // Optionally, check that at least one rate is present and has expected fields
        if (!rates.isEmpty()) {
            MortgageRateResponse rate = rates.get(0);
            assertThat(rate.getMaturityPeriod()).isNotNull();
            assertThat(rate.getInterestRate()).isNotNull();
        }
    }
}

