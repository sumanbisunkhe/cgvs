package com.techcrushers.nishpachhya.dto;

import lombok.Builder;

@Builder
public record MatchResultDto(
        UserDto student,
        UserDto university) {
}
