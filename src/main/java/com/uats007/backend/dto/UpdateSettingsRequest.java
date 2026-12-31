package com.uats007.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.time.LocalTime;

public record UpdateSettingsRequest(
        String locale,
        String theme,
        LocalTime dayStart,
        LocalTime dayEnd,
        @Min(0) @Max(23) Integer rolloverHour,
        @Positive Integer waterGoal) {}
