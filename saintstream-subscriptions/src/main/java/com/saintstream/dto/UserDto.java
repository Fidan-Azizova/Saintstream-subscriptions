package com.saintstream.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import java.time.LocalDateTime;

// password_hash burada ümumiyyətlə yoxdur
@JsonNaming(SnakeCaseStrategy.class)
public record UserDto(int id, String username, String email, LocalDateTime createdAt) {
}
