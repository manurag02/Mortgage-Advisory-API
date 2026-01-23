//package com.mortgage.app.repository;
//
//import com.mortgage.app.entity.MortgageApplication;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//
//import java.util.Optional;
//
//@Repository
//public interface MortgageApplicationRepository extends JpaRepository<MortgageApplication, Long> {
//
//    /**
//     * Find mortgage application by application ID
//     * @param applicationId Unique application identifier
//     * @return Optional mortgage application
//     */
//    Optional<MortgageApplication> findByApplicationId(String applicationId);
//
//    /**
//     * Check if application ID already exists
//     * @param applicationId Application identifier to check
//     * @return true if exists, false otherwise
//     */
//    boolean existsByApplicationId(String applicationId);
//}
