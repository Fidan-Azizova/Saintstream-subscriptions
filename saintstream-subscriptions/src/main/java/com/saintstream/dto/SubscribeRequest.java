package com.saintstream.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record SubscribeRequest(
        @Schema(example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        Integer planId,
        @Schema(allowableValues = {"monthly", "yearly"}, example = "monthly",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String billingCycle,
        @Schema(example = "false", defaultValue = "false")
        Boolean isTrial) {
}
