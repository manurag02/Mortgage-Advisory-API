package com.mortgage.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class MortgageAdvisoryApplication {
    public static void main(String[] args) {
        SpringApplication.run(MortgageAdvisoryApplication.class, args);
    }
}
