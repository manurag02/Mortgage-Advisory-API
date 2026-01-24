package com.mortgage.app.controller;

import com.mortgage.app.dto.MortgageRateResponse;
import com.mortgage.app.service.MortgageRatesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MortgageRatesControllerTest {

    @Mock
    private MortgageRatesService mortgageRatesService;

    @InjectMocks
    private MortgageRatesController mortgageRatesController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(mortgageRatesController).build();
    }

    @Test
    void shouldReturnLatestMortgageRates() throws Exception {
        List<MortgageRateResponse> responses = List.of(
                new MortgageRateResponse(10, new BigDecimal("3.6"), java.time.LocalDateTime.now()),
                new MortgageRateResponse(15, new BigDecimal("4.0"), java.time.LocalDateTime.now())
        );
        when(mortgageRatesService.getMortgageRates()).thenReturn(responses);

        mockMvc.perform(get("/api/v1/interest-rates")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].maturityPeriod").value(10))
                .andExpect(jsonPath("$[0].interestRate").value(3.6))
                .andExpect(jsonPath("$[1].maturityPeriod").value(15))
                .andExpect(jsonPath("$[1].interestRate").value(4.0));
    }

    @Test
    void shouldReturnEmptyListWhenNoRates() throws Exception {
        when(mortgageRatesService.getMortgageRates()).thenReturn(List.of());
        mockMvc.perform(get("/api/v1/interest-rates")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
