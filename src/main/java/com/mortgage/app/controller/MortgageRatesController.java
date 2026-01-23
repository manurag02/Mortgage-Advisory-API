package com.mortgage.app.controller;

import com.mortgage.app.dto.MortgageRateResponse;
import com.mortgage.app.service.MortgageRatesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Mortgage Rates", description = "Latest Mortgage Rates Listing services")
public class MortgageRatesController {

    private final MortgageRatesService mortgageRatesService;

    @GetMapping("/interest-rates")
    @Operation(
        summary = "Get latest mortgage rates",
        description = "Returns the latest mortgage rates for each maturity period.",
        responses = {
            @ApiResponse(
                responseCode = "200",
                description = "List of latest mortgage rates",
                content = @Content(
                    mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = MortgageRateResponse.class))
                )
            )
        }
    )
    public List<MortgageRateResponse> getLatestMortgageRates() {
        log.info("Fetching latest mortgage rates");
        return mortgageRatesService.getMortgageRates();
    }

}
