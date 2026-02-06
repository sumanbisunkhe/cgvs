package com.techcrushers.nishpachhya.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReviewCreateDto(
        @NotNull int targetId,
        @NotNull @Min(1) @Max(5) Integer rating,
        @NotBlank String comment) {
}
