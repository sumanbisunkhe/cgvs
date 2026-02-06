package com.techcrushers.nishpachhya.dto;

import lombok.Builder;

@Builder
public record ReviewRequestDto(
        int studentId,
        int targetId,
        Integer rating,
        String comment) {
}
