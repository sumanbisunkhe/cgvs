package com.techcrushers.nishpachhya.entity;

import com.techcrushers.nishpachhya.enums.FieldOfStudy;
import com.techcrushers.nishpachhya.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "students ")
@PrimaryKeyJoinColumn(name = "user_id")
@Getter
@Setter
public class Student extends User {
    private Double gpa;
    private Integer ieltsScore;

    @Enumerated(EnumType.STRING)
    private FieldOfStudy fieldOfInterest;

    private Double annualBudget;
    private boolean isVisaApproved = false;

    private String transcriptUrl;
    private String visaProofUrl;

    @Enumerated(EnumType.STRING)
    private VerificationStatus visaVerificationStatus = VerificationStatus.PENDING;
}
