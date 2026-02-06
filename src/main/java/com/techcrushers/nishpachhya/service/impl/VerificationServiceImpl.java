package com.techcrushers.nishpachhya.service.impl;

import com.techcrushers.nishpachhya.dto.UserDto;
import com.techcrushers.nishpachhya.entity.Consultancy;
import com.techcrushers.nishpachhya.entity.Student;
import com.techcrushers.nishpachhya.enums.VerificationStatus;
import com.techcrushers.nishpachhya.enums.FileType;
import com.techcrushers.nishpachhya.exception.NotFoundException;
import com.techcrushers.nishpachhya.mapper.UserMapper;
import com.techcrushers.nishpachhya.repository.ConsultancyRepository;
import com.techcrushers.nishpachhya.repository.StudentRepository;
import com.techcrushers.nishpachhya.service.StorageService;
import com.techcrushers.nishpachhya.service.VerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VerificationServiceImpl implements VerificationService {

    private final ConsultancyRepository consultancyRepository;
    private final StudentRepository studentRepository;
    private final UserMapper userMapper;
    private final StorageService storageService;

    @Override
    @Transactional
    public void verifyConsultancy(int id, VerificationStatus status) {
        Consultancy consultancy = consultancyRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Consultancy", "not found with id: " + id));

        consultancy.setVerificationStatus(status);
        if (status == VerificationStatus.VERIFIED) {
            consultancy.setActive(true);
        } else if (status == VerificationStatus.REJECTED) {
            consultancy.setActive(false);
        }
        consultancyRepository.save(consultancy);
    }

    @Override
    @Transactional
    public void verifyStudentVisa(int id, VerificationStatus status) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Student", "not found with id: " + id));

        student.setVisaVerificationStatus(status);
        if (status == VerificationStatus.VERIFIED) {
            student.setVisaApproved(true);
        } else {
            student.setVisaApproved(false);
        }
        studentRepository.save(student);
    }

    @Override
    public List<UserDto> getPendingConsultancies() {
        return consultancyRepository.findByVerificationStatus(VerificationStatus.PENDING).stream()
                .map(userMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDto> getPendingStudents() {
        return studentRepository.findByVisaVerificationStatus(VerificationStatus.PENDING).stream()
                .map(userMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void submitConsultancyDocuments(MultipartFile panFile, MultipartFile moeFile) {
        Authentication authentication = SecurityContextHolder
                .getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String email = authentication.getName();
        Consultancy consultancy = consultancyRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Consultancy", "not found with email: " + email));

        if (panFile != null && !panFile.isEmpty()) {
            if (consultancy.getPanDocumentUrl() != null) {
                storageService.deleteFile(consultancy.getPanDocumentUrl());
            }
            String url = storageService.uploadFile(panFile, FileType.PAN_DOC);
            consultancy.setPanDocumentUrl(url);
        }

        if (moeFile != null && !moeFile.isEmpty()) {
            if (consultancy.getMoeDocumentUrl() != null) {
                storageService.deleteFile(consultancy.getMoeDocumentUrl());
            }
            String url = storageService.uploadFile(moeFile, FileType.MOE_DOC);
            consultancy.setMoeDocumentUrl(url);
        }

        consultancy.setVerificationStatus(VerificationStatus.PENDING);
        consultancyRepository.save(consultancy);
    }
}
