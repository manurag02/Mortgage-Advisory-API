package com.mortgage.app.service;

import com.mortgage.app.config.MortgageRatesInitializer;
import com.mortgage.app.dto.MortgageRateResponse;
import com.mortgage.app.entity.MortgageRate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

class MortgageRatesServiceImplTest {

    @Mock
    private MortgageRatesInitializer mortgageRatesInitializer;

    @InjectMocks
    private MortgageRatesServiceImpl mortgageRatesService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldReturnLatestRatesForEachMaturityPeriod() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime yesterday = now.minusDays(1);
        List<MortgageRate> rates = List.of(
                MortgageRate.builder().maturityPeriod(10).interestRate(new BigDecimal("3.5")).lastUpdate(yesterday).build(),
                MortgageRate.builder().maturityPeriod(10).interestRate(new BigDecimal("3.6")).lastUpdate(now).build(),
                MortgageRate.builder().maturityPeriod(15).interestRate(new BigDecimal("4.0")).lastUpdate(now).build()
        );
        when(mortgageRatesInitializer.getAllRates()).thenReturn(rates);

        List<MortgageRateResponse> result = mortgageRatesService.getMortgageRates();

        assertThat(result).hasSize(2);
        assertThat(result).anyMatch(r -> r.getMaturityPeriod() == 10 && r.getInterestRate().compareTo(new BigDecimal("3.6")) == 0);
        assertThat(result).anyMatch(r -> r.getMaturityPeriod() == 15 && r.getInterestRate().compareTo(new BigDecimal("4.0")) == 0);
    }

    @Test
    void shouldReturnEmptyListWhenNoRates() {
        when(mortgageRatesInitializer.getAllRates()).thenReturn(List.of());
        List<MortgageRateResponse> result = mortgageRatesService.getMortgageRates();
        assertThat(result).isEmpty();
    }

    @Test
    void shouldHandleSingleRate() {
        LocalDateTime now = LocalDateTime.now();
        List<MortgageRate> rates = List.of(
                MortgageRate.builder().maturityPeriod(20).interestRate(new BigDecimal("4.5")).lastUpdate(now).build()
        );
        when(mortgageRatesInitializer.getAllRates()).thenReturn(rates);
        List<MortgageRateResponse> result = mortgageRatesService.getMortgageRates();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getMaturityPeriod()).isEqualTo(20);
        assertThat(result.get(0).getInterestRate()).isEqualTo(new BigDecimal("4.5"));
    }
}

