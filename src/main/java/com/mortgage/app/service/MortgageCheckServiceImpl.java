package com.mortgage.app.service;

import com.mortgage.app.dto.MortgageCheckRequest;
import com.mortgage.app.dto.MortgageCheckResponse;
import com.mortgage.app.entity.MortgageApplication;
import com.mortgage.app.exception.ApplicationNotFoundException;
import com.mortgage.app.repository.MortgageApplicationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MortgageCheckServiceImpl implements MortgageCheckService {

    private final MortgageApplicationRepository repository;

    @Override
    @Transactional
    public MortgageCheckResponse assessEligibility(MortgageCheckRequest request) {
        log.info("Processing mortgage eligibility assessment for applicant: {}", request.getEmail());

        boolean isFeasible =
                request.getLoanAmount() != null && request.getIncome() != null && request.getHomeValue() != null &&
                request.getLoanAmount().compareTo(request.getIncome().multiply(BigDecimal.valueOf(4))) <= 0 &&
                request.getLoanAmount().compareTo(request.getHomeValue()) <= 0 &&
                request.getLoanAmount().compareTo(BigDecimal.ZERO) > 0 &&
                request.getIncome().compareTo(BigDecimal.ZERO) > 0 &&
                request.getHomeValue().compareTo(BigDecimal.ZERO) > 0;

        BigDecimal monthlyCosts = BigDecimal.ZERO;
        if (isFeasible) {
            // For demo, use a fixed 5% annual interest rate
            monthlyCosts = request.getLoanAmount()
                    .multiply(BigDecimal.valueOf(0.05))
                    .divide(BigDecimal.valueOf(12), BigDecimal.ROUND_HALF_UP);
        }

        String applicationId = UUID.randomUUID().toString();
        MortgageApplication application = buildApplication(request, applicationId);
        application.setFeasible(isFeasible);
        application.setMonthlyCosts(monthlyCosts);
        repository.save(application);

        return MortgageCheckResponse.builder()
                .applicationId(applicationId)
                .isFeasible(isFeasible)
                .monthlyCosts(monthlyCosts)
                .build();
    }

    @Override
    public MortgageCheckResponse getApplicationStatus(String applicationId) {
        MortgageApplication application = repository.findByApplicationId(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));
        return buildResponse(application);
    }


    private MortgageApplication buildApplication(MortgageCheckRequest request, String applicationId) {
        return MortgageApplication.builder()
                .applicationId(applicationId)
                .email(request.getEmail())
                .income(request.getIncome())
                .loanAmount(request.getLoanAmount())
                .homeValue(request.getHomeValue())
                .maturityPeriod(request.getMaturityPeriod())
                .build();
    }


    private MortgageCheckResponse buildResponse(MortgageApplication application) {
        return MortgageCheckResponse.builder()
                .applicationId(application.getApplicationId())
                .isFeasible(application.isFeasible())
                .monthlyCosts(application.getMonthlyCosts())
                .build();
    }
}
