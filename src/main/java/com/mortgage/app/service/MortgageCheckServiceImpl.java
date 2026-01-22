package com.mortgage.app.service;

import com.mortgage.app.dto.MortgageCheckRequest;
import com.mortgage.app.dto.MortgageCheckResponse;
import com.mortgage.app.entity.MortgageApplication;
import com.mortgage.app.repository.MortgageApplicationRepository;
import com.mortgage.app.exception.ApplicationNotFoundException;
import com.mortgage.app.exception.TooManyApplicationsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class MortgageCheckServiceImpl implements MortgageCheckService {
    
    private final MortgageApplicationRepository repository;
    private final ApplicationNumberGenerator applicationNumberGenerator;

    private static final double MAX_DEBT_TO_INCOME_RATIO = 43.0;
    private static final double MAX_LOAN_TO_VALUE_RATIO = 95.0;
    private static final int MIN_CREDIT_SCORE = 580;
    private static final int MIN_AGE = 18;
    private static final int MAX_APPLICATIONS_PER_DAY = 3;

    @Override
    @Transactional
    public MortgageCheckResponse assessEligibility(MortgageCheckRequest request) {
        log.info("Processing mortgage eligibility assessment for applicant: {}", request.getEmail());

        validateApplicationFrequency(request.getEmail());

        String applicationId = applicationNumberGenerator.generateApplicationNumber();
        MortgageApplication application = buildApplication(request, applicationId);

        boolean isFeasible = evaluateApplication(application);
        BigDecimal monthlyCosts = calculateMonthlyCosts(application, isFeasible);

        application.setFeasible(isFeasible);
        application.setMonthlyCosts(monthlyCosts);
        application.setCreatedAt(LocalDateTime.now());

        repository.save(application);

        log.info("Assessment completed for application {}: feasible={}", applicationId, isFeasible);

        return buildResponse(application);
    }
    
    @Override
    public MortgageCheckResponse getApplicationStatus(String applicationId) {
        log.info("Retrieving status for application: {}", applicationId);

        MortgageApplication application = repository.findByApplicationId(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));

        return buildResponse(application);
    }

    private void validateApplicationFrequency(String email) {
        LocalDate today = LocalDate.now();
        long todayCount = repository.countByEmailAndCreatedAtBetween(
                email,
                today.atStartOfDay(),
                today.plusDays(1).atStartOfDay()
        );

        if (todayCount >= MAX_APPLICATIONS_PER_DAY) {
            throw new TooManyApplicationsException("Daily application limit exceeded");
        }
    }

    private MortgageApplication buildApplication(MortgageCheckRequest request, String applicationId) {
        return MortgageApplication.builder()
                .applicationId(applicationId)
                .email(request.getEmail())
                .income(request.getIncome())
                .loanAmount(request.getLoanAmount())
                .homeValue(request.getHomeValue())
                .build();
    }

    private boolean evaluateApplication(MortgageApplication application) {
        double debtToIncomeRatio = calculateDebtToIncomeRatio(application);
        double loanToValueRatio = calculateLoanToValueRatio(application);

        return debtToIncomeRatio <= MAX_DEBT_TO_INCOME_RATIO &&
               loanToValueRatio <= MAX_LOAN_TO_VALUE_RATIO;
    }

    private double calculateDebtToIncomeRatio(MortgageApplication application) {
        BigDecimal monthlyPayment = calculateMonthlyCosts(application, true);
        BigDecimal monthlyIncome = application.getIncome().divide(BigDecimal.valueOf(12), 2, BigDecimal.ROUND_HALF_UP);
        return monthlyPayment.divide(monthlyIncome, 4, BigDecimal.ROUND_HALF_UP).doubleValue() * 100;
    }

    private double calculateLoanToValueRatio(MortgageApplication application) {
        return application.getLoanAmount().divide(application.getHomeValue(), 4, BigDecimal.ROUND_HALF_UP).doubleValue() * 100;
    }
    
    private BigDecimal calculateMonthlyCosts(MortgageApplication application, boolean isFeasible) {
        if (!isFeasible) {
            return BigDecimal.ZERO;
        }

        // Simplified monthly payment calculation (principal + interest at 6.5% APR for 30 years)
        BigDecimal loanAmount = application.getLoanAmount();
        double monthlyRate = 0.065 / 12;
        int numPayments = 30 * 12;

        double monthlyPayment = loanAmount.doubleValue() *
                (monthlyRate * Math.pow(1 + monthlyRate, numPayments)) /
                (Math.pow(1 + monthlyRate, numPayments) - 1);

        return BigDecimal.valueOf(monthlyPayment).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    private MortgageCheckResponse buildResponse(MortgageApplication application) {
        return MortgageCheckResponse.builder()
                .applicationId(application.getApplicationId())
                .isFeasible(application.isFeasible())
                .monthlyCosts(application.getMonthlyCosts())
                .build();
    }
}
