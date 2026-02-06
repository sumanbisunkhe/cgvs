package com.techcrushers.nishpachhya.service.impl;

import com.techcrushers.nishpachhya.dto.ReviewCreateDto;
import com.techcrushers.nishpachhya.dto.ReviewDto;
import com.techcrushers.nishpachhya.entity.Consultancy;
import com.techcrushers.nishpachhya.entity.Review;
import com.techcrushers.nishpachhya.entity.Student;
import com.techcrushers.nishpachhya.entity.User;
import com.techcrushers.nishpachhya.exception.NotFoundException;
import com.techcrushers.nishpachhya.repository.ConsultancyRepository;
import com.techcrushers.nishpachhya.repository.ReviewRepository;
import com.techcrushers.nishpachhya.repository.StudentRepository;
import com.techcrushers.nishpachhya.repository.UserRepository;
import com.techcrushers.nishpachhya.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final ConsultancyRepository consultancyRepository;

    @Override
    @Transactional
    public ReviewDto createReview(ReviewCreateDto createDto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        Student student = (Student) userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Student", "not found"));

        User target = userRepository.findById(createDto.targetId())
                .orElseThrow(() -> new NotFoundException("Target User", "not found"));

        Review review = new Review();
        review.setStudent(student);
        review.setTarget(target);
        review.setRating(createDto.rating());
        review.setComment(createDto.comment());

        // If student's visa is approved, mark review as verified
        review.setVerified(student.isVisaApproved());

        Review savedReview = reviewRepository.save(review);

        // If target is consultancy, update its average rating
        if (target instanceof Consultancy consultancy) {
            updateConsultancyRating(consultancy);
        }

        return mapToDto(savedReview);
    }

    @Override
    public List<ReviewDto> getReviewsForTarget(int targetId) {
        return reviewRepository.findByTargetId(targetId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private void updateConsultancyRating(Consultancy consultancy) {
        List<Review> reviews = reviewRepository.findByTargetId(consultancy.getId());
        double avg = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);
        consultancy.setRating(avg);
        consultancyRepository.save(consultancy);
    }

    private ReviewDto mapToDto(Review review) {
        return ReviewDto.builder()
                .id(review.getId())
                .studentId(review.getStudent().getId())
                .studentName(review.getStudent().getFirstName() + " " + review.getStudent().getLastName())
                .targetId(review.getTarget().getId())
                .targetName(review.getTarget().getFirstName() + " " + review.getTarget().getLastName())
                .rating(review.getRating())
                .comment(review.getComment())
                .isVerified(review.isVerified())
                .createdAt(review.getCreatedAt())
                .build();
    }
}
