package com.techcrushers.nishpachhya.entity;

import com.techcrushers.nishpachhya.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "consultancies")
@PrimaryKeyJoinColumn(name = "user_id")
@Getter
@Setter
public class Consultancy extends User {
    private String panNumber;
    private boolean isMoeCertified;
    private String address;
    private String contactNumber;
    private Double rating = 0.0;

    private String panDocumentUrl;
    private String moeDocumentUrl;
    private String guidanceVideoUrl;

    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus = VerificationStatus.PENDING;
}
