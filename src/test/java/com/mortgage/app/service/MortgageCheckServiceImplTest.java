package com.mortgage.app.service;

import com.mortgage.app.dto.MortgageCheckRequest;
import com.mortgage.app.dto.MortgageCheckResponse;
import com.mortgage.app.repository.MortgageApplicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for MortgageCheckServiceImpl
 */
@ExtendWith(MockitoExtension.class)
class MortgageCheckServiceImplTest {

    @Mock
    private MortgageApplicationRepository repository;

    @InjectMocks
    private MortgageCheckServiceImpl mortgageCheckService;

    private MortgageCheckRequest baseRequest() {
        return MortgageCheckRequest.builder()
                .email("test@example.com")
                .income(new BigDecimal("80000"))
                .loanAmount(new BigDecimal("300000"))
                .homeValue(new BigDecimal("350000"))
                .maturityPeriod(20)
                .build();
    }

    @BeforeEach
    void setUp() {
        // No-op, handled by MockitoExtension
    }

    @org.junit.jupiter.api.Test
    void shouldReturnFeasibleWhenLoanWithinLimits() {
        MortgageCheckRequest request = baseRequest();
        MortgageCheckResponse response = mortgageCheckService.assessEligibility(request);
        assertThat(response.isFeasible()).isTrue();
        assertThat(response.getMonthlyCosts()).isNotNull();
    }

    @org.junit.jupiter.api.Test
    void shouldReturnNotFeasibleWhenLoanExceedsFourTimesIncome() {
        MortgageCheckRequest request = baseRequest().toBuilder()
                .loanAmount(new BigDecimal("400001")) // 80000 * 4 = 320000, so this exceeds
                .build();
        MortgageCheckResponse response = mortgageCheckService.assessEligibility(request);
        assertThat(response.isFeasible()).isFalse();
    }

    @org.junit.jupiter.api.Test
    void shouldReturnNotFeasibleWhenLoanExceedsHomeValue() {
        MortgageCheckRequest request = baseRequest().toBuilder()
                .loanAmount(new BigDecimal("400000"))
                .homeValue(new BigDecimal("350000"))
                .build();
        MortgageCheckResponse response = mortgageCheckService.assessEligibility(request);
        assertThat(response.isFeasible()).isFalse();
    }

    @org.junit.jupiter.api.Test
    void shouldReturnFeasibleWhenLoanEqualsFourTimesIncomeAndHomeValue() {
        MortgageCheckRequest request = baseRequest().toBuilder()
                .loanAmount(new BigDecimal("320000")) // 80000 * 4
                .homeValue(new BigDecimal("320000"))
                .build();
        MortgageCheckResponse response = mortgageCheckService.assessEligibility(request);
        assertThat(response.isFeasible()).isTrue();
    }

    @org.junit.jupiter.api.Test
    void shouldReturnNotFeasibleForZeroOrNegativeValues() {
        MortgageCheckRequest zeroIncome = baseRequest().toBuilder().income(BigDecimal.ZERO).build();
        MortgageCheckRequest negativeLoan = baseRequest().toBuilder().loanAmount(new BigDecimal("-1000")).build();
        MortgageCheckRequest zeroHomeValue = baseRequest().toBuilder().homeValue(BigDecimal.ZERO).build();
        assertThat(mortgageCheckService.assessEligibility(zeroIncome).isFeasible()).isFalse();
        assertThat(mortgageCheckService.assessEligibility(negativeLoan).isFeasible()).isFalse();
        assertThat(mortgageCheckService.assessEligibility(zeroHomeValue).isFeasible()).isFalse();
    }
}
