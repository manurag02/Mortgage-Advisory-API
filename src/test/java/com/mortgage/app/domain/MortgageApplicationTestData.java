package com.mortgage.app.domain;


import com.mortgage.app.entity.MortgageApplication;

import java.math.BigDecimal;
import java.util.List;

public class MortgageApplicationTestData {

    public static List<MortgageApplication> generateApplications() {
        return List.of(
                MortgageApplication.builder()
                        .applicationId("app001")
                        .email("user1@example.com")
                        .income(new BigDecimal("80000"))
                        .loanAmount(new BigDecimal("300000"))
                        .homeValue(new BigDecimal("350000"))
                        .maturityPeriod(20)
                        .build(),
                MortgageApplication.builder()
                        .applicationId("app002")
                        .email("user2@example.com")
                        .income(new BigDecimal("5000"))
                        .loanAmount(new BigDecimal("200000"))
                        .homeValue(new BigDecimal("250000"))
                        .maturityPeriod(15)
                        .build(),
                MortgageApplication.builder()
                        .applicationId("app003")
                        .email("user3@example.com")
                        .income(new BigDecimal("120000"))
                        .loanAmount(new BigDecimal("400000"))
                        .homeValue(new BigDecimal("300000")) // <-- fix here
                        .maturityPeriod(25)
                        .build(),
                MortgageApplication.builder()
                        .applicationId("app004")
                        .email("user4@example.com")
                        .income(new BigDecimal("30000"))
                        .loanAmount(new BigDecimal("100000"))
                        .homeValue(new BigDecimal("120000"))
                        .maturityPeriod(10)
                        .build(),
                MortgageApplication.builder()
                        .applicationId("app005")
                        .email("user5@example.com")
                        .income(new BigDecimal("95000"))
                        .loanAmount(new BigDecimal("350000"))
                        .homeValue(new BigDecimal("400000"))
                        .maturityPeriod(30)
                        .build()
        );
    }
}
