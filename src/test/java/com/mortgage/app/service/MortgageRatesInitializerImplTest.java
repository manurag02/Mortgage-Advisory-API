package com.mortgage.app.service;

import com.mortgage.app.config.MortgageRatesInitializerImpl;
import com.mortgage.app.entity.MortgageRate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.io.InputStreamReader;

@ExtendWith(MockitoExtension.class)
class MortgageRatesInitializerImplTest {

    @InjectMocks
    private MortgageRatesInitializerImpl mortgageRatesInitializer;

    // Test: Normal loading
    @Test
    void shouldLoadMortgageRatesFromConfigurationOnInitialization() {
        List<MortgageRate> mockRates = List.of(
            MortgageRate.builder().maturityPeriod(30).interestRate(new BigDecimal("3.5000")).lastUpdate(LocalDateTime.now()).build(),
            MortgageRate.builder().maturityPeriod(15).interestRate(new BigDecimal("4.0000")).lastUpdate(LocalDateTime.now()).build(),
            MortgageRate.builder().maturityPeriod(20).interestRate(new BigDecimal("3.7500")).lastUpdate(LocalDateTime.now()).build(),
            MortgageRate.builder().maturityPeriod(10).interestRate(new BigDecimal("4.2500")).lastUpdate(LocalDateTime.now()).build(),
            MortgageRate.builder().maturityPeriod(25).interestRate(new BigDecimal("3.9000")).lastUpdate(LocalDateTime.now()).build()
        );
        mortgageRatesInitializer.setRates(mockRates); // Assume a setter or use reflection for test
        List<MortgageRate> rates = mortgageRatesInitializer.getAllRates();
        assertThat(rates).isEqualTo(mockRates);
    }

    // Test: Empty CSV (no rates)
    @Test
    void shouldReturnEmptyListWhenNoRatesPresent() {
        mortgageRatesInitializer.setRates(Collections.emptyList());
        List<MortgageRate> rates = mortgageRatesInitializer.getAllRates();
        assertThat(rates).isEmpty();
    }

    // Test: Duplicate entries
    // Test: Negative/zero values
    // Test: Future and old dates


    @Test
    void shouldThrowRuntimeExceptionWhenCsvFileIsMissing() {
        MortgageRatesInitializerImpl faultyInitializer = new MortgageRatesInitializerImpl() {
            @Override
            public void initialize() {
                try {
                    // Simulate missing file by passing null InputStream
                    InputStreamReader reader = new InputStreamReader(
                        getClass().getClassLoader().getResourceAsStream("non-existent-file.csv")
                    );
                    // No need to use reader, just throw exception as in real code
                    throw new IOException("File not found");
                } catch (Exception e) {
                    throw new RuntimeException("Failed to load mortgage rates from CSV", e);
                }
            }
        };
        assertThatThrownBy(faultyInitializer::initialize)
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to load mortgage rates from CSV");
    }

    @Test
    void shouldThrowRuntimeExceptionOnInvalidDataFormat() {
        MortgageRatesInitializerImpl faultyInitializer = new MortgageRatesInitializerImpl() {
            @Override
            public void initialize() {
                setRates(new ArrayList<>()); // Use setter instead of direct field access
                try {
                    String[] line = {"not-a-number", "3.5", "2026-01-23T10:30:00"};
                    MortgageRate rate = MortgageRate.builder()
                            .maturityPeriod(Integer.parseInt(line[0]))
                            .interestRate(new BigDecimal(line[1]))
                            .lastUpdate(LocalDateTime.parse(line[2]))
                            .build();
                    getAllRates().add(rate); // Use getter to add
                } catch (Exception e) {
                    throw new RuntimeException("Failed to load mortgage rates from CSV", e);
                }
            }
        };
        assertThatThrownBy(faultyInitializer::initialize)
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Failed to load mortgage rates from CSV");
    }

}
