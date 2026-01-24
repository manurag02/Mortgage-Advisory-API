package com.mortgage.app.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for mortgage eligibility assessment request containing applicant and loan information
 */
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MortgageCheckRequest {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Valid email address is required")
    private String email;

    @NotNull(message = "Income is required")
    @DecimalMin(value = "1.00", message = "Income must be greater than 0")
    private BigDecimal income;
    
    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "1000.00", message = "Loan amount must be at least $1,000")
    private BigDecimal loanAmount;

    @NotNull(message = "Home value is required")
    @DecimalMin(value = "1000.00", message = "Home value must be at least $1,000")
    private BigDecimal homeValue;

    @NotNull(message = "Maturity period is required")
    private Integer maturityPeriod;
}
