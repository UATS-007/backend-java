package com.uats007.backend.dto;

import java.time.LocalTime;

public record UpdateSettingsRequest(
        String locale,
        String theme,
        LocalTime dayStart,
        LocalTime dayEnd,
        Integer rolloverHour,
        Integer waterGoal
) {}
