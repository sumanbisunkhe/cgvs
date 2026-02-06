package com.techcrushers.nishpachhya.controller;

import com.techcrushers.nishpachhya.dto.ApiResponse;
import com.techcrushers.nishpachhya.dto.ReviewCreateDto;
import com.techcrushers.nishpachhya.dto.ReviewDto;
import com.techcrushers.nishpachhya.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<ReviewDto>> createReview(@Valid @RequestBody ReviewCreateDto createDto) {
        return ResponseEntity
                .ok(ApiResponse.success("Review created successfully", reviewService.createReview(createDto)));
    }

    @GetMapping("/target/{targetId}")
    public ResponseEntity<ApiResponse<List<ReviewDto>>> getReviewsForTarget(@PathVariable int targetId) {
        return ResponseEntity
                .ok(ApiResponse.success("Reviews fetched successfully", reviewService.getReviewsForTarget(targetId)));
    }
}
