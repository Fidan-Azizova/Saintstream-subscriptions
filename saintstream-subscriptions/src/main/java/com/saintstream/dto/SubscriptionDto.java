package com.saintstream.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.LocalDateTime;

@JsonNaming(SnakeCaseStrategy.class)
public record SubscriptionDto(int id, int planId, String billingCycle, boolean isTrial,
                              String status, LocalDateTime startedAt, LocalDateTime expiresAt) {
}
