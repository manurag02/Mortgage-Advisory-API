package com.mortgage.app.config;

import com.mortgage.app.entity.MortgageRate;
import com.mortgage.app.repository.MortgageRateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * Component to initialize mortgage rates data on application startup
 * Creates sample mortgage rates from various lenders for testing and demo purposes
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MortgageRateDataInitializer implements CommandLineRunner {

    private final MortgageRateRepository mortgageRateRepository;

    @Override
    public void run(String... args) throws Exception {
        if (mortgageRateRepository.count() == 0) {
            log.info("Initializing mortgage rates data...");
            initializeMortgageRates();
            log.info("Mortgage rates data initialized successfully");
        } else {
            log.info("Mortgage rates data already exists, skipping initialization");
        }
    }

    private void initializeMortgageRates() {
        List<MortgageRate> rates = Arrays.asList(
            MortgageRate.builder()
                .lenderName("First National Bank")
                .maturityPeriod(15)
                .interestRate(new BigDecimal("6.2500"))
                .annualPercentageRate(new BigDecimal("6.3500"))
                .minCreditScore(650)
                .build(),
                
            MortgageRate.builder()
                .lenderName("Community Credit Union")
                .maturityPeriod(30)
                .interestRate(new BigDecimal("6.5000"))
                .annualPercentageRate(new BigDecimal("6.6200"))
                .minCreditScore(620)
                .build(),
                
            MortgageRate.builder()
                .lenderName("Prime Lending Corp")
                .maturityPeriod(30)
                .interestRate(new BigDecimal("6.1250"))
                .annualPercentageRate(new BigDecimal("6.2400"))
                .minCreditScore(700)
                .build(),
                
            MortgageRate.builder()
                .lenderName("Regional Trust Bank")
                .maturityPeriod(15)
                .interestRate(new BigDecimal("5.8750"))
                .annualPercentageRate(new BigDecimal("5.9800"))
                .minCreditScore(720)
                .build(),
                
            MortgageRate.builder()
                .lenderName("Metro Savings & Loan")
                .maturityPeriod(30)
                .interestRate(new BigDecimal("6.7500"))
                .annualPercentageRate(new BigDecimal("6.8800"))
                .minCreditScore(580)
                .build()
        );

        mortgageRateRepository.saveAll(rates);
        log.info("Created {} mortgage rates", rates.size());
    }
}
