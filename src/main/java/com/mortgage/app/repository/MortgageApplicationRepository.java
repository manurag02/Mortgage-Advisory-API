package com.mortgage.app.repository;

import com.mortgage.app.entity.MortgageApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MortgageApplicationRepository extends JpaRepository<MortgageApplication, Long> {

    /**
     * Find mortgage application by application ID
     * @param applicationId Unique application identifier
     * @return Optional mortgage application
     */
    Optional<MortgageApplication> findByApplicationId(String applicationId);

}
