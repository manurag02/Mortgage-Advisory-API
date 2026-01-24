package com.mortgage.app.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MortgageAssessmentResult {
    private String applicationId;
    private boolean feasible;
    private BigDecimal monthlyCosts;
}
