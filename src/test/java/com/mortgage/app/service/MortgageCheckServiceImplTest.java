package com.mortgage.app.service;

import com.mortgage.app.dto.MortgageCheckRequest;
import com.mortgage.app.dto.MortgageCheckResponse;
import com.mortgage.app.entity.MortgageApplication;
import com.mortgage.app.exception.ApplicationNotFoundException;
import com.mortgage.app.exception.TooManyApplicationsException;
import com.mortgage.app.repository.MortgageApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

/**
 * Unit tests for MortgageCheckServiceImpl
 */
@ExtendWith(MockitoExtension.class)
class MortgageCheckServiceImplTest {

    @Mock
    private MortgageApplicationRepository applicationRepository;

    @Mock
    private ApplicationNumberGenerator applicationNumberGenerator;

    @InjectMocks
    private MortgageCheckServiceImpl mortgageCheckService;

    @Test
    void shouldApproveMortgageWhenEligibilityCriteriaMet() {
        // Given
        MortgageCheckRequest request = MortgageCheckRequest.builder()
                .email("test@example.com")
                .income(new BigDecimal("100000"))
                .loanAmount(new BigDecimal("200000"))
                .homeValue(new BigDecimal("300000"))
                .build();

        when(applicationRepository.countByEmailAndCreatedAtBetween(anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(0L);
        when(applicationNumberGenerator.generateApplicationNumber()).thenReturn("MTG2401011234");
        when(applicationRepository.save(any(MortgageApplication.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MortgageCheckResponse response = mortgageCheckService.assessEligibility(request);

        // Then
        assertThat(response.getApplicationId()).isEqualTo("MTG2401011234");
        assertThat(response.isFeasible()).isTrue();
        assertThat(response.getMonthlyCosts()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    void shouldDeclineMortgageWhenDebtToIncomeRatioTooHigh() {
        // Given
        MortgageCheckRequest request = MortgageCheckRequest.builder()
                .email("test@example.com")
                .income(new BigDecimal("50000"))
                .loanAmount(new BigDecimal("400000"))
                .homeValue(new BigDecimal("500000"))
                .build();

        when(applicationRepository.countByEmailAndCreatedAtBetween(anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(0L);
        when(applicationNumberGenerator.generateApplicationNumber()).thenReturn("MTG2401011234");
        when(applicationRepository.save(any(MortgageApplication.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MortgageCheckResponse response = mortgageCheckService.assessEligibility(request);

        // Then
        assertThat(response.getApplicationId()).isEqualTo("MTG2401011234");
        assertThat(response.isFeasible()).isFalse();
        assertThat(response.getMonthlyCosts()).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void shouldThrowExceptionWhenDailyApplicationLimitExceeded() {
        // Given
        MortgageCheckRequest request = MortgageCheckRequest.builder()
                .email("test@example.com")
                .income(new BigDecimal("75000"))
                .loanAmount(new BigDecimal("200000"))
                .homeValue(new BigDecimal("250000"))
                .build();

        when(applicationRepository.countByEmailAndCreatedAtBetween(anyString(), any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(3L);

        // When & Then
        assertThatThrownBy(() -> mortgageCheckService.assessEligibility(request))
                .isInstanceOf(TooManyApplicationsException.class)
                .hasMessage("Daily application limit exceeded");
    }

    @Test
    void shouldReturnApplicationStatusWhenExists() {
        // Given
        String applicationId = "MTG2401011234";
        MortgageApplication application = MortgageApplication.builder()
                .applicationId(applicationId)
                .isFeasible(true)
                .monthlyCosts(new BigDecimal("1200.50"))
                .build();

        when(applicationRepository.findByApplicationId(applicationId))
                .thenReturn(Optional.of(application));

        // When
        MortgageCheckResponse response = mortgageCheckService.getApplicationStatus(applicationId);

        // Then
        assertThat(response.getApplicationId()).isEqualTo(applicationId);
        assertThat(response.isFeasible()).isTrue();
        assertThat(response.getMonthlyCosts()).isEqualTo(new BigDecimal("1200.50"));
    }

    @Test
    void shouldThrowExceptionWhenApplicationNotFound() {
        // Given
        String applicationId = "INVALID123";
        when(applicationRepository.findByApplicationId(applicationId))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> mortgageCheckService.getApplicationStatus(applicationId))
                .isInstanceOf(ApplicationNotFoundException.class)
                .hasMessage("Application not found: " + applicationId);
    }
}
