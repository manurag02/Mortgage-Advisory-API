package com.mortgage.app.repository;

import com.mortgage.app.entity.MortgageRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MortgageRateRepository extends JpaRepository<MortgageRate, Long> {
    
    /**
     * Find mortgage rate by maturity period
     * @param maturityPeriod Loan maturity period in years
     * @return Optional mortgage rate
     */
    Optional<MortgageRate> findByMaturityPeriod(Integer maturityPeriod);
    
    /**
     * Find all rates ordered by maturity period
     * @return List of rates ordered by maturity period
     */
    List<MortgageRate> findAllByOrderByMaturityPeriodAsc();

    /**
     * Find rates for qualifying credit scores, ordered by interest rate
     * @param creditScore Minimum credit score requirement
     * @return List of qualifying rates sorted by interest rate
     */
    List<MortgageRate> findByMinCreditScoreLessThanEqualOrderByInterestRateAsc(Integer creditScore);
}
