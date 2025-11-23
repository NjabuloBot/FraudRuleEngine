package com.fre.controller;

import com.fre.FraudCheckResult;
import com.fre.repository.FraudCheckResultRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1")
public class ResultController {

    private final FraudCheckResultRepository resultRepository;

    public ResultController(FraudCheckResultRepository resultRepository) {
        this.resultRepository = resultRepository;
    }

    @Operation(summary = "Get fraud check result by checkId",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Result found",
                            content = @Content(schema = @Schema(implementation = FraudCheckResult.class))),
                    @ApiResponse(responseCode = "404", description = "Result not found")
            })
    @GetMapping("/results/{checkId}")
    public ResponseEntity<FraudCheckResult> getResult(@PathVariable String checkId) {
        return ResponseEntity.of(resultRepository.findByCheckId(checkId));
    }
}
