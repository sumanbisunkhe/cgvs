package com.techcrushers.nishpachhya.mapper;

import com.techcrushers.nishpachhya.dto.UserDto;
import com.techcrushers.nishpachhya.entity.Consultancy;
import com.techcrushers.nishpachhya.entity.Student;
import com.techcrushers.nishpachhya.entity.University;
import com.techcrushers.nishpachhya.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserDto mapToDto(User user) {
        UserDto.UserDtoBuilder builder = UserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .middleName(user.getMiddleName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole())
                .profilePictureUrl(user.getProfilePictureUrl())
                .isEmailVerified(user.isEmailVerified())
                .isActive(user.isActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt());

        if (user instanceof Student student) {
            builder.gpa(student.getGpa())
                    .ieltsScore(student.getIeltsScore())
                    .fieldOfInterest(student.getFieldOfInterest())
                    .annualBudget(student.getAnnualBudget())
                    .isVisaApproved(student.isVisaApproved())
                    .transcriptUrl(student.getTranscriptUrl())
                    .visaProofUrl(student.getVisaProofUrl())
                    .visaVerificationStatus(student.getVisaVerificationStatus());
        } else if (user instanceof University university) {
            builder.country(university.getCountry())
                    .minGpaRequired(university.getMinGpaRequired())
                    .averageTuitionFee(university.getAverageTuitionFee())
                    .websiteUrl(university.getWebsiteUrl());
        } else if (user instanceof Consultancy consultancy) {
            builder.panNumber(consultancy.getPanNumber())
                    .isMoeCertified(consultancy.isMoeCertified())
                    .address(consultancy.getAddress())
                    .contactNumber(consultancy.getContactNumber())
                    .rating(consultancy.getRating())
                    .panDocumentUrl(consultancy.getPanDocumentUrl())
                    .moeDocumentUrl(consultancy.getMoeDocumentUrl())
                    .guidanceVideoUrl(consultancy.getGuidanceVideoUrl())
                    .verificationStatus(consultancy.getVerificationStatus());
        }
        return builder.build();
    }
}
