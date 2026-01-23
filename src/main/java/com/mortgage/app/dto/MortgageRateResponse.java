package com.mortgage.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for mortgage rate response containing rate and payment information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MortgageRateResponse {

    private Integer maturityPeriod;
    private BigDecimal interestRate;
    private LocalDateTime lastUpdate;

    //    private BigDecimal monthlyPayment;
}
