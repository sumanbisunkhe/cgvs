package com.techcrushers.nishpachhya.dto;

import com.techcrushers.nishpachhya.enums.FieldOfStudy;
import com.techcrushers.nishpachhya.enums.Role;
import lombok.Builder;

@Builder
public record UserRegistrationDto(
        String firstName,
        String middleName,
        String lastName,
        String email,
        String password,
        Role role,

        // Optional specific fields
        Double gpa,
        Integer ieltsScore,
        FieldOfStudy fieldOfInterest,
        Double annualBudget, // Student

        String country,
        Double minGpaRequired,
        Double averageTuitionFee,
        String websiteUrl, // University

        String panNumber,
        Boolean isMoeCertified,
        String address,
        String contactNumber // Consultancy
) {
}
