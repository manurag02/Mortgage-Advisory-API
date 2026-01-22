package com.mortgage.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for mortgage rate response containing rate and payment information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MortgageRateResponse {
    
    private String lenderName;
    private BigDecimal interestRate;
    private BigDecimal annualPercentageRate;
    private BigDecimal monthlyPayment;
    private Integer loanTermYears;
}
