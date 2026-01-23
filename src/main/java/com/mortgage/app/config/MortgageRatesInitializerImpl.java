// src/main/java/com/mortgage/app/config/MortgageRatesInitializerImpl.java
package com.mortgage.app.config;

import com.mortgage.app.entity.MortgageRate;
import com.opencsv.CSVReader;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class MortgageRatesInitializerImpl implements MortgageRatesInitializer {

    private List<MortgageRate> rates = new ArrayList<>();

    // Can be improved with more robust CSV parsing and validation
    @PostConstruct
    public void initialize() {
        try (CSVReader reader = new CSVReader(new InputStreamReader(
                new ClassPathResource("mortgage-rates.csv").getInputStream()))) {
            String[] line;
            int rowNum = 1; // header is row 0
            reader.readNext(); // skip header
            while ((line = reader.readNext()) != null) {
                rowNum++;
                if (isBlankOrInvalid(line)) {
                    // Log and skip blank or invalid lines
                    log.error("[WARN] Skipping blank or invalid row {} in mortgage-rates.csv: {}", rowNum, String.join(",", line));
                    continue;
                }
                try {
                    MortgageRate rate = parseMortgageRate(line);
                    rates.add(rate);
                } catch (RuntimeException e) {
                    // Log and skip invalid data rows
                    log.error("[WARN] Skipping invalid row {} in mortgage-rates.csv: {}", rowNum, e.getMessage());
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load mortgage rates from CSV", e);
        }
    }

    private boolean isBlankOrInvalid(String[] line) {
        if (line == null || line.length < 3) return true;
        for (int i = 0; i < 3; i++) {
            if (line[i] == null || line[i].trim().isEmpty()) return true;
        }
        return false;
    }

    private MortgageRate parseMortgageRate(String[] line) {
        // Defensive: already checked for null/length in caller
        String maturityStr = line[0].trim();
        String interestStr = line[1].trim();
        String lastUpdateStr = line[2].trim();

        Integer maturityPeriod = tryParseInt(maturityStr, "maturity period");
        BigDecimal interestRate = tryParseBigDecimal(interestStr, "interest rate");
        LocalDateTime lastUpdate = tryParseDate(lastUpdateStr, "last update date");

        if (maturityPeriod <= 0) {
            throw new RuntimeException("Maturity period must be positive: " + maturityPeriod);
        }
        if (interestRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Interest rate must be positive: " + interestRate);
        }
        return MortgageRate.builder()
                .maturityPeriod(maturityPeriod)
                .interestRate(interestRate)
                .lastUpdate(lastUpdate)
                .build();
    }

    private Integer tryParseInt(String value, String fieldName) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid " + fieldName + ": '" + value + "'", e);
        }
    }

    private BigDecimal tryParseBigDecimal(String value, String fieldName) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid " + fieldName + ": '" + value + "'", e);
        }
    }

    private LocalDateTime tryParseDate(String value, String fieldName) {
        try {
            return LocalDateTime.parse(value);
        } catch (Exception e) {
            throw new RuntimeException("Invalid " + fieldName + ": '" + value + "'", e);
        }
    }

    @Override
    public List<MortgageRate> getAllRates() {
        return rates;
    }

    // For testing only
    public void setRates(List<MortgageRate> rates) {
        this.rates = rates;
    }
}