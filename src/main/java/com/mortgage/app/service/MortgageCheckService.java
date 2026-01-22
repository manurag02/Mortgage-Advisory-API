package com.mortgage.app.service;

import com.mortgage.app.dto.MortgageCheckRequest;
import com.mortgage.app.dto.MortgageCheckResponse;

/**
 * Service interface for mortgage eligibility assessment
 */
public interface MortgageCheckService {

    /**
     * Assess mortgage eligibility for an applicant
     * @param request Mortgage application details
     * @return Assessment response with eligibility status and monthly costs
     */
    MortgageCheckResponse assessEligibility(MortgageCheckRequest request);

    /**
     * Get the status of an existing application
     * @param applicationId Application identifier
     * @return Current application status
     */
    MortgageCheckResponse getApplicationStatus(String applicationId);
}
