//package com.mortgage.app.service;
//
//import com.mortgage.app.repository.MortgageApplicationRepository;
//import lombok.RequiredArgsConstructor;
//import org.springframework.stereotype.Service;
//
//import java.security.SecureRandom;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//
///**
// * Service for generating unique application numbers
// */
//@Service
//@RequiredArgsConstructor
//public class ApplicationNumberGenerator {
//
//    private final MortgageApplicationRepository applicationRepository;
//    private final SecureRandom random = new SecureRandom();
//
//    /**
//     * Generate a unique application ID
//     * Format: MTG + YYMMDD + 4-digit random number
//     * @return Unique application ID
//     */
//    public String generateApplicationNumber() {
//        String applicationId;
//        do {
//            applicationId = generateUniqueId();
//        } while (applicationRepository.existsByApplicationId(applicationId));
//
//        return applicationId;
//    }
//
//    private String generateUniqueId() {
//        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMdd"));
//        int randomNumber = 1000 + random.nextInt(9000); // 4-digit random number
//        return "MTG" + timestamp + randomNumber;
//    }
//}
