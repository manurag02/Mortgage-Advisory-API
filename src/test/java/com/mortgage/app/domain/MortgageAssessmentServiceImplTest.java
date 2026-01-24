package com.mortgage.app.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static com.mortgage.app.domain.MortgageApplicationTestData.generateApplications;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
public class MortgageAssessmentServiceImplTest {

    @Mock
    private com.mortgage.app.service.MortgageRatesService mortgageRatesService;

    @InjectMocks
    private MortgageAssessmentServiceImpl mortgageAssessmentServiceImpl;

    @BeforeEach
    void setup() {
        // Stub the rate lookup for all periods to return 0.05 (5%)
        lenient().when(mortgageRatesService.getMortgageRateByPeriod(org.mockito.ArgumentMatchers.anyInt()))
                .thenReturn(new java.math.BigDecimal("0.05"));
    }

    @Test
    public void shouldCalculateMortgageFeasibilityBasedOnRules() {
        // Case 1: Feasible (amount <= 4*income, amount <= home value)
        var app1 = generateApplications().get(0); // income=80000, loan=300000, home=350000
        var result1 = mortgageAssessmentServiceImpl.assessMortgage(app1);
        assertTrue(result1.isFeasible());

        // Case 2: Infeasible (amount > 4*income)
        var app2 = generateApplications().get(1); // income=50000, loan=200000, home=250000
        var result2 = mortgageAssessmentServiceImpl.assessMortgage(app2);
        assertFalse(result2.isFeasible());

        // Case 3: Infeasible (amount > home value)
        var app3 = generateApplications().get(2); // income=120000, loan=400000, home=300000
        System.out.println("app3: income=" + app3.getIncome() + ", loan=" + app3.getLoanAmount() + ", home=" + app3.getHomeValue());
        var result3 = mortgageAssessmentServiceImpl.assessMortgage(app3);
        System.out.println("result3.isFeasible() = " + result3.isFeasible());
        assertFalse(result3.isFeasible());

        // Case 4: Feasible (amount == 4*income, amount == home value)
        var app4 = generateApplications().get(3); // income=30000, loan=120000, home=120000
        var result4 = mortgageAssessmentServiceImpl.assessMortgage(app4);
        assertTrue(result4.isFeasible());
    }

    @Test
    public void shouldReturnNotFeasibleWhenIncomeIsZeroOrNegative() {
        var app = generateApplications().get(0).toBuilder().income(BigDecimal.ZERO).build();
        var result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());

        app = generateApplications().get(0).toBuilder().income(new BigDecimal("-1000")).build();
        result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());
    }

    @Test
    public void shouldReturnNotFeasibleWhenLoanAmountIsZeroOrNegative() {
        var app = generateApplications().get(0).toBuilder().loanAmount(BigDecimal.ZERO).build();
        var result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());

        app = generateApplications().get(0).toBuilder().loanAmount(new BigDecimal("-1000")).build();
        result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());
    }

    @Test
    public void shouldReturnNotFeasibleWhenHomeValueIsZeroOrNegative() {
        var app = generateApplications().get(0).toBuilder().homeValue(BigDecimal.ZERO).build();
        var result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());

        app = generateApplications().get(0).toBuilder().homeValue(new BigDecimal("-1000")).build();
        result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());
    }

    @Test
    public void shouldReturnNotFeasibleWhenMaturityPeriodIsZeroOrNegative() {
        var app = generateApplications().get(0).toBuilder().maturityPeriod(0).build();
        var result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());

        app = generateApplications().get(0).toBuilder().maturityPeriod(-5).build();
        result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());
    }

    @Test
    public void shouldReturnNotFeasibleWhenAnyFieldIsNull() {
        var app = generateApplications().get(0).toBuilder().income(null).build();
        var result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());

        app = generateApplications().get(0).toBuilder().loanAmount(null).build();
        result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());

        app = generateApplications().get(0).toBuilder().homeValue(null).build();
        result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());

        app = generateApplications().get(0).toBuilder().maturityPeriod(null).build();
        result = mortgageAssessmentServiceImpl.assessMortgage(app);
        assertFalse(result.isFeasible());
    }
}
