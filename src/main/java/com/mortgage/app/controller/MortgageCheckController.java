package com.mortgage.app.controller;

import com.mortgage.app.dto.MortgageCheckRequest;
import com.mortgage.app.dto.MortgageCheckResponse;
import com.mortgage.app.service.MortgageCheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/api/mortgage-check ")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Mortgage Advisory", description = "Mortgage eligibility assessment and advisory services")
public class MortgageCheckController {

    private final MortgageCheckService mortgageCheckService;

    @PostMapping("/mortgage-check")
    @Operation(summary = "Assess mortgage eligibility",
              description = "Evaluate mortgage feasibility and calculate monthly payment terms based on applicant information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Mortgage assessment completed successfully",
                    content = @Content(mediaType = "application/json",
                                     schema = @Schema(implementation = MortgageCheckResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
            @ApiResponse(responseCode = "429", description = "Too many requests - daily limit exceeded")
    })
    public ResponseEntity<MortgageCheckResponse> assessMortgageEligibility(
            @Parameter(description = "Mortgage application details for eligibility assessment")
            @Valid @RequestBody MortgageCheckRequest request) {

        log.info("Processing mortgage eligibility assessment for income: {}", request.getIncome());

        MortgageCheckResponse response = mortgageCheckService.assessEligibility(request);

        log.info("Mortgage assessment completed. Application ID: {}, Feasible: {}",
                response.getApplicationId(), response.isFeasible());

        return ResponseEntity.ok(response);
    }

//    @GetMapping("/applications/{applicationId}")
//    @Operation(summary = "Get application status",
//              description = "Retrieve the current status and details of a mortgage application")
//    @ApiResponses(value = {
//            @ApiResponse(responseCode = "200", description = "Application status retrieved successfully",
//                    content = @Content(mediaType = "application/json",
//                                     schema = @Schema(implementation = MortgageCheckResponse.class))),
//            @ApiResponse(responseCode = "404", description = "Application not found")
//    })
//    public ResponseEntity<MortgageCheckResponse> getApplicationStatus(
//            @Parameter(description = "Unique application identifier")
//            @PathVariable String applicationId) {
//
//        log.info("Retrieving status for application ID: {}", applicationId);
//
//        MortgageCheckResponse response = mortgageCheckService.getApplicationStatus(applicationId);
//        return ResponseEntity.ok(response);
//    }
}
