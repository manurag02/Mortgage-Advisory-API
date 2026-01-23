//package com.mortgage.app.service;
//
//import com.mortgage.app.dto.MortgageCheckRequest;
//import com.mortgage.app.dto.MortgageCheckResponse;
//import com.mortgage.app.entity.MortgageApplication;
//import com.mortgage.app.repository.MortgageApplicationRepository;
//import com.mortgage.app.exception.ApplicationNotFoundException;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.math.BigDecimal;
//import java.time.LocalDateTime;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class MortgageCheckServiceImpl implements MortgageCheckService {
//
//    private final MortgageApplicationRepository repository;
//    private final ApplicationNumberGenerator applicationNumberGenerator;
//
//    @Override
//    @Transactional
//    public MortgageCheckResponse assessEligibility(MortgageCheckRequest request) {
//        log.info("Processing mortgage eligibility assessment for applicant: {}", request.getEmail());
//
//        String applicationId = applicationNumberGenerator.generateApplicationNumber();
//        MortgageApplication application = buildApplication(request, applicationId);
//
//        application.setFeasible(true);
//        application.setMonthlyCosts(BigDecimal.valueOf(2000.00).setScale(2));
//        application.setCreatedAt(LocalDateTime.now());
//
//        repository.save(application);
//
//        log.info("Assessment completed for application {}", applicationId);
//
//        return buildResponse(application);
//    }
//
//    @Override
//    public MortgageCheckResponse getApplicationStatus(String applicationId) {
//        log.info("Retrieving status for application: {}", applicationId);
//
//        MortgageApplication application = repository.findByApplicationId(applicationId)
//                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));
//
//        return buildResponse(application);
//    }
//
//    private MortgageApplication buildApplication(MortgageCheckRequest request, String applicationId) {
//        return MortgageApplication.builder()
//                .applicationId(applicationId)
//                .email(request.getEmail())
//                .income(request.getIncome())
//                .loanAmount(request.getLoanAmount())
//                .homeValue(request.getHomeValue())
//                .build();
//    }
//
//
//    private MortgageCheckResponse buildResponse(MortgageApplication application) {
//        return MortgageCheckResponse.builder()
//                .applicationId(application.getApplicationId())
//                .isFeasible(application.isFeasible())
//                .monthlyCosts(application.getMonthlyCosts())
//                .build();
//    }
//}

