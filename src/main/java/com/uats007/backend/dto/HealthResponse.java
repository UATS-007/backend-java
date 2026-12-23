package com.uats007.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record HealthResponse(
        @Schema(description = "Application health status", example = "ok") String message) {}
