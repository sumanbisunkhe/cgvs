package com.techcrushers.nishpachhya.dto;

import lombok.Builder;

@Builder
public record ReviewDto(
        Long id,
        int studentId,
        String studentName,
        int targetId,
        String targetName,
        Integer rating,
        String comment,
        boolean isVerified,
        java.time.LocalDateTime createdAt) {
}
