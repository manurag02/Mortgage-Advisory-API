package com.mortgage.app.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MortgageRateDataInitializer implements CommandLineRunner {

    @Override
    public void run(String... args) {
        log.info("Dummy mortgage rate data initializer - no rates loaded");
    }
}
