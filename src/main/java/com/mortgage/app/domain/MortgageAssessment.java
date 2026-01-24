package com.mortgage.app.domain;

import com.mortgage.app.entity.MortgageApplication;

public interface MortgageAssessment {

    MortgageAssessmentResult assessMortgage(MortgageApplication application);
}
