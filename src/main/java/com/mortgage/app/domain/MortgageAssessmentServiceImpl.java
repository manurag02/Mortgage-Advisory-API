package com.mortgage.app.domain;

import com.mortgage.app.entity.MortgageApplication;
import com.mortgage.app.service.MortgageRatesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class MortgageAssessmentServiceImpl implements MortgageAssessment {

    @Autowired
    private MortgageRatesService mortgageRatesService;

    @Override
    public MortgageAssessmentResult assessMortgage(MortgageApplication application) {
        if (application == null || application.getIncome() == null || application.getLoanAmount() == null || application.getHomeValue() == null || application.getMaturityPeriod() == null) {
            return MortgageAssessmentResult.builder()
                    .applicationId(application != null ? application.getApplicationId() : null)
                    .feasible(false)
                    .monthlyCosts(BigDecimal.ZERO)
                    .build();
        }
        boolean isFeasible =
                application.getLoanAmount().compareTo(application.getIncome().multiply(BigDecimal.valueOf(4))) <= 0 &&
                        application.getLoanAmount().compareTo(application.getHomeValue()) <= 0 &&
                        application.getLoanAmount().compareTo(BigDecimal.ZERO) > 0 &&
                        application.getIncome().compareTo(BigDecimal.ZERO) > 0 &&
                        application.getHomeValue().compareTo(BigDecimal.ZERO) > 0 &&
                        application.getMaturityPeriod() > 0;

        if (isFeasible) {

            BigDecimal monthlyCosts = application.getLoanAmount()
                    .multiply(mortgageRatesService.getMortgageRateByPeriod(application.getMaturityPeriod()))
                    .divide(BigDecimal.valueOf(12), BigDecimal.ROUND_HALF_UP);

            return MortgageAssessmentResult.builder()
                    .applicationId(application.getApplicationId())
                    .feasible(true)
                    .monthlyCosts(monthlyCosts)
                    .build();
        } else {
            return MortgageAssessmentResult.builder()
                    .applicationId(application.getApplicationId())
                    .feasible(false)
                    .monthlyCosts(BigDecimal.ZERO)
                    .build();
        }

    }
}
