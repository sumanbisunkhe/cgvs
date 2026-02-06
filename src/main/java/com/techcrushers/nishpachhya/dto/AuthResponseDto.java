package com.techcrushers.nishpachhya.dto;

import lombok.Builder;

@Builder
public record AuthResponseDto(
        String token,
        long expiresIn, // in milliseconds
        UserDto user) {
}
