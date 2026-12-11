package com.saintstream.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;

// Profil cavabında description yoxdur, ona görə null olanda göstərilmir
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PlanSummaryDto(int id, String name, String description, BigDecimal price) {
}
