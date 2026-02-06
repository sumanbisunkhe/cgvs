package com.techcrushers.nishpachhya.service;

import com.techcrushers.nishpachhya.dto.ReviewCreateDto;
import com.techcrushers.nishpachhya.dto.ReviewDto;

import java.util.List;

public interface ReviewService {
    /**
     * Creates a new review for a target user (University/Consultancy).
     * If the student's visa is verified, the review is marked as verified.
     */
    ReviewDto createReview(ReviewCreateDto createDto);

    /**
     * Gets all reviews for a specific target user.
     */
    List<ReviewDto> getReviewsForTarget(int targetId);
}
