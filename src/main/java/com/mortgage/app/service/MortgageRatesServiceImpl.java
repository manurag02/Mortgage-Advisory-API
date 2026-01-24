package com.mortgage.app.service;

import com.mortgage.app.config.MortgageRatesInitializer;
import com.mortgage.app.dto.MortgageRateResponse;
import com.mortgage.app.entity.MortgageRate;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MortgageRatesServiceImpl implements MortgageRatesService{

    @Resource
    MortgageRatesInitializer mortgageRatesInitializer;

    @Override
    public List<MortgageRateResponse> getMortgageRates() {
        List<MortgageRate> mortgageRateList = mortgageRatesInitializer.getAllRates();

        // Group by maturityPeriod and pick the latest by lastUpdate
        List<MortgageRate> latestRates = mortgageRateList.stream()
                .collect(Collectors.toMap(
                        MortgageRate::getMaturityPeriod,
                        rate -> rate,
                        (r1, r2) -> r1.getLastUpdate().isAfter(r2.getLastUpdate()) ? r1 : r2
                ))
                .values()
                .stream()
                .toList();

        return latestRates.stream()
                .map(rate -> new MortgageRateResponse(
                        rate.getMaturityPeriod(),
                        rate.getInterestRate(),
                        rate.getLastUpdate()
                ))
                .toList();
    }

    @Override
    public BigDecimal getMortgageRateByPeriod(Integer maturityPeriod) {
        return mortgageRatesInitializer.getAllRates().stream()
                .filter(rate -> rate.getMaturityPeriod().equals(maturityPeriod))
                .max((r1, r2) -> r1.getLastUpdate().compareTo(r2.getLastUpdate()))
                .map(MortgageRate::getInterestRate)
                .orElseThrow(() -> new IllegalArgumentException("No rate found for maturity period: " + maturityPeriod));
    }
}
