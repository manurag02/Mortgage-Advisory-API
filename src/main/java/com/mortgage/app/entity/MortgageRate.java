package com.mortgage.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "mortgage_rates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MortgageRate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "lender_name", nullable = false, length = 100)
    private String lenderName;

    @Column(name = "maturity_period", nullable = false)
    private Integer maturityPeriod;
    
    @Column(name = "interest_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal interestRate;
    
    @Column(name = "annual_percentage_rate", nullable = false, precision = 5, scale = 4)
    private BigDecimal annualPercentageRate;

    @Column(name = "min_credit_score", nullable = false)
    private Integer minCreditScore;

    @Column(name = "last_update", nullable = false)
    private LocalDateTime lastUpdate;
    
    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        lastUpdate = LocalDateTime.now();
    }
}
