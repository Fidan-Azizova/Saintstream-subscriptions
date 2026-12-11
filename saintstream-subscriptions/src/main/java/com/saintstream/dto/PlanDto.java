package com.saintstream.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.math.BigDecimal;
import java.util.List;

@JsonNaming(SnakeCaseStrategy.class)
public record PlanDto(int id, String name, String description, BigDecimal price,
                      boolean isPopular, String billingCycle, List<FeatureDto> features) {
}
