package com.mortgage.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "mortgage_applications")
@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MortgageApplication {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "application_id", nullable = false, unique = true, length = 36)
    private String applicationId;
    
    @Column(name = "email", nullable = false, length = 255)
    private String email;

    @Column(name = "income", nullable = false, precision = 15, scale = 2)
    private BigDecimal income;
    
    @Column(name = "loan_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal loanAmount;

    @Column(name = "home_value", nullable = false, precision = 15, scale = 2)
    private BigDecimal homeValue;
    
    @Column(name = "is_feasible", nullable = false)
    private boolean isFeasible;

    @Column(name = "monthly_costs", precision = 15, scale = 2)
    private BigDecimal monthlyCosts;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "maturity_period", nullable = false)
    private Integer maturityPeriod;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
