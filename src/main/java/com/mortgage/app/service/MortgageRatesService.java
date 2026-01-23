package com.mortgage.app.service;

import com.mortgage.app.dto.MortgageRateResponse;

import java.util.List;

public interface MortgageRatesService {

    List<MortgageRateResponse> getMortgageRates();
}
