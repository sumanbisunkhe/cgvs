package com.techcrushers.nishpachhya.dto;

import com.techcrushers.nishpachhya.enums.FieldOfStudy;
import lombok.Builder;

@Builder
public record UserUpdateDto(
                // Common fields
                String firstName,
                String middleName,
                String lastName,
                String profilePictureUrl,

                // Student-specific fields
                Double gpa,
                Integer ieltsScore,
                FieldOfStudy fieldOfInterest,
                Double annualBudget,

                // University-specific fields
                String country,
                Double minGpaRequired,
                Double averageTuitionFee,
                String websiteUrl,

                // Consultancy-specific fields
                String panNumber,
                Boolean isMoeCertified,
                String address,
                String contactNumber,

                // Document fields
                String transcriptUrl,
                String visaProofUrl,
                String panDocumentUrl,
                String moeDocumentUrl,
                String guidanceVideoUrl) {
}
