package com.mortgage.app.repository;

import com.mortgage.app.entity.MortgageRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MortgageRateRepository extends JpaRepository<MortgageRate, Long> {
    List<MortgageRate> findByMaturityPeriod(Integer maturityPeriod);

    MortgageRate findTopByMaturityPeriodOrderByLastUpdateDesc(Integer maturityPeriod);

    List<MortgageRate> findAllByOrderByLastUpdateDesc();
}
