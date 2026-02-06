package com.techcrushers.nishpachhya.controller;

import com.techcrushers.nishpachhya.dto.ApiResponse;
import com.techcrushers.nishpachhya.dto.UserDto;
import com.techcrushers.nishpachhya.enums.VerificationStatus;
import com.techcrushers.nishpachhya.service.VerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/verify")
@RequiredArgsConstructor
public class VerificationController {

    private final VerificationService verificationService;

    @GetMapping("/consultancies/pending")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<UserDto>>> getPendingConsultancies() {
        return ResponseEntity.ok(
                ApiResponse.success("Pending consultancies fetched", verificationService.getPendingConsultancies()));
    }

    @GetMapping("/students/pending")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<List<UserDto>>> getPendingStudents() {
        return ResponseEntity.ok(ApiResponse.success("Pending student visa verifications fetched",
                verificationService.getPendingStudents()));
    }

    @PostMapping("/consultancy/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> verifyConsultancy(@PathVariable int id,
            @RequestParam VerificationStatus status) {
        verificationService.verifyConsultancy(id, status);
        return ResponseEntity.ok(ApiResponse.success("Consultancy verification status updated to " + status, null));
    }

    @PostMapping("/student-visa/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    public ResponseEntity<ApiResponse<Void>> verifyStudentVisa(@PathVariable int id,
            @RequestParam VerificationStatus status) {
        verificationService.verifyStudentVisa(id, status);
        return ResponseEntity.ok(ApiResponse.success("Student visa verification status updated to " + status, null));
    }

    @PostMapping("/submit-documents")
    @PreAuthorize("hasRole('CONSULTANCY')")
    public ResponseEntity<ApiResponse<Void>> submitDocuments(
            @RequestParam(value = "panFile", required = false) MultipartFile panFile,
            @RequestParam(value = "moeFile", required = false) MultipartFile moeFile) {
        verificationService.submitConsultancyDocuments(panFile, moeFile);
        return ResponseEntity.ok(ApiResponse.success("Documents submitted for verification successfully", null));
    }
}
