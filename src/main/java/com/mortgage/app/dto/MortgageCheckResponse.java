package com.mortgage.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for mortgage check response containing feasibility and monthly costs
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MortgageCheckResponse {
    
    private String applicationId;
    private boolean isFeasible;
    private BigDecimal monthlyCosts;
}

