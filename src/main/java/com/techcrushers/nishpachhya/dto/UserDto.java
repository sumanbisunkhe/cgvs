package com.techcrushers.nishpachhya.dto;

import com.techcrushers.nishpachhya.enums.FieldOfStudy;
import com.techcrushers.nishpachhya.enums.Role;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record UserDto(
                int id,
                String firstName,
                String middleName,
                String lastName,
                String email,
                Role role,
                String profilePictureUrl,
                boolean isEmailVerified,
                boolean isActive,
                LocalDateTime createdAt,
                LocalDateTime updatedAt,

                // Student fields
                Double gpa,
                Integer ieltsScore,
                FieldOfStudy fieldOfInterest,
                Double annualBudget,
                Boolean isVisaApproved,

                // University fields
                String country,
                Double minGpaRequired,
                Double averageTuitionFee,
                String websiteUrl,

                // Consultancy fields
                String panNumber,
                Boolean isMoeCertified,
                String address,
                String contactNumber,
                Double rating,

                // Document and Verification fields
                String transcriptUrl,
                String visaProofUrl,
                com.techcrushers.nishpachhya.enums.VerificationStatus visaVerificationStatus,
                String panDocumentUrl,
                String moeDocumentUrl,
                String guidanceVideoUrl,
                com.techcrushers.nishpachhya.enums.VerificationStatus verificationStatus) {
}
