package com.mortgage.app.service;

import com.mortgage.app.dto.MortgageRateResponse;

import java.math.BigDecimal;
import java.util.List;

public interface MortgageRatesService {

    List<MortgageRateResponse> getMortgageRates();

    BigDecimal getMortgageRateByPeriod(Integer maturityPeriod);
}
