package com.mortgage.app.config;

import com.mortgage.app.entity.MortgageRate;

import java.util.List;

public interface MortgageRatesInitializer {

    public List<MortgageRate> getAllRates();
}
