package com.saintstream.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record ProfileData(
        UserDto user,
        @Schema(nullable = true, description = "Aktiv abunəlik yoxdursa null")
        MySubscriptionDto subscription) {
}
