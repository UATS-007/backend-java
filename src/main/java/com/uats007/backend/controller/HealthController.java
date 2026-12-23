package com.uats007.backend.controller;

import com.uats007.backend.dto.HealthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @Operation(
            summary = "Check application health",
            description = "Checks whether the backend application is running.")
    @ApiResponse(responseCode = "200", description = "Application is running")
    @GetMapping(value = "/health", produces = "application/json")
    public HealthResponse health() {
        return new HealthResponse("ok");
    }
}
