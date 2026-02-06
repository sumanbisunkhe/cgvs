package com.techcrushers.nishpachhya.service;

import com.techcrushers.nishpachhya.dto.UserDto;
import com.techcrushers.nishpachhya.enums.VerificationStatus;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface VerificationService {
    /**
     * Updates the status of a consultancy's verification.
     */
    void verifyConsultancy(int id, VerificationStatus status);

    /**
     * Updates the status of a student's visa verification.
     */
    void verifyStudentVisa(int id, VerificationStatus status);

    /**
     * Returns a list of consultancies that are pending verification.
     */
    List<UserDto> getPendingConsultancies();

    /**
     * Returns a list of students that are pending visa verification.
     */
    List<UserDto> getPendingStudents();

    /**
     * Submits PAN and MOE documents for consultancy verification.
     */
    void submitConsultancyDocuments(MultipartFile panFile, MultipartFile moeFile);
}
