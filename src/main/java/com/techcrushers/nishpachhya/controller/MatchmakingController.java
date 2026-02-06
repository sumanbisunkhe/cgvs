package com.techcrushers.nishpachhya.controller;

import com.techcrushers.nishpachhya.dto.ApiResponse;
import com.techcrushers.nishpachhya.dto.MatchResultDto;
import com.techcrushers.nishpachhya.dto.UserDto;
import com.techcrushers.nishpachhya.entity.Student;
import com.techcrushers.nishpachhya.entity.University;
import com.techcrushers.nishpachhya.enums.Role;
import com.techcrushers.nishpachhya.mapper.UserMapper;
import com.techcrushers.nishpachhya.service.MatchmakingService;
import com.techcrushers.nishpachhya.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/matchmaking")
@RequiredArgsConstructor
public class MatchmakingController {

    private final MatchmakingService matchmakingService;
    private final UserMapper userMapper;
    private final UserService userService;

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @GetMapping("/run")
    public ResponseEntity<ApiResponse<List<MatchResultDto>>> runMatchmaking() {
        Map<Student, University> matches = matchmakingService.runMatchmaking();

        List<MatchResultDto> results = matches.entrySet().stream()
                .map(entry -> new MatchResultDto(
                        userMapper.mapToDto(entry.getKey()),
                        userMapper.mapToDto(entry.getValue())))
                .collect(Collectors.toList());

        return ResponseEntity.ok(ApiResponse.success("Global matchmaking completed successfully", results));
    }

    @GetMapping("/my-match")
    public ResponseEntity<ApiResponse<UserDto>> getMyMatch() {
        // 1. Get current logged in student
        UserDto currentUser = userService.getMyProfile();

        if (currentUser.role() != Role.STUDENT) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Only students can view their matches",
                    HttpStatus.BAD_REQUEST));
        }

        // 2. Run/Get matches
        Map<Student, University> allMatches = matchmakingService.runMatchmaking();

        // 3. Find the university matched to this student
        University matchedUni = allMatches.entrySet().stream()
                .filter(entry -> entry.getKey().getId() == currentUser.id())
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);

        if (matchedUni == null) {
            return ResponseEntity.ok(ApiResponse.success("No match found for your profile at this time", null));
        }

        return ResponseEntity.ok(ApiResponse.success("Match found successfully", userMapper.mapToDto(matchedUni)));
    }
}
