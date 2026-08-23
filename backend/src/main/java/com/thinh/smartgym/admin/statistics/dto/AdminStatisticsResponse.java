package com.thinh.smartgym.admin.statistics.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Số liệu tổng quan phục vụ Dashboard Admin")
public record AdminStatisticsResponse(
        long totalMembers,
        long activeSubscriptions,
        long totalExercises,
        BigDecimal totalConfirmedSubscriptionValue,
        Instant generatedAt
) {
}
