package com.mortgage.app.service;

import com.mortgage.app.dto.MortgageRateResponse;
import com.mortgage.app.entity.MortgageRate;
import com.mortgage.app.repository.MortgageRateRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MortgageRatesServiceImpl implements MortgageRatesService {

    private final MortgageRateRepository mortgageRateRepository;

    public MortgageRatesServiceImpl(MortgageRateRepository mortgageRateRepository) {
        this.mortgageRateRepository = mortgageRateRepository;
    }

    @Override
    public List<MortgageRateResponse> getMortgageRates() {
        // Return all rates ordered by lastUpdate descending
        return mortgageRateRepository.findAllByOrderByLastUpdateDesc().stream()
                .map(rate -> new MortgageRateResponse(
                        rate.getMaturityPeriod(),
                        rate.getInterestRate(),
                        rate.getLastUpdate()
                ))
                .toList();
    }

    @Override
    public BigDecimal getMortgageRateByPeriod(Integer maturityPeriod) {
        MortgageRate rate = mortgageRateRepository.findTopByMaturityPeriodOrderByLastUpdateDesc(maturityPeriod);
        if (rate == null) {
            throw new IllegalArgumentException("No rate found for maturity period: " + maturityPeriod);
        }
        return rate.getInterestRate();
    }
}
