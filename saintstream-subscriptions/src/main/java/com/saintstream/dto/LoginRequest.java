package com.saintstream.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
        @Schema(example = "leyla@test.com") String email,
        @Schema(example = "password123") String password) {
}
