package com.techcrushers.nishpachhya.service.impl;

import com.techcrushers.nishpachhya.dto.UserDto;
import com.techcrushers.nishpachhya.dto.UserRegistrationDto;
import com.techcrushers.nishpachhya.dto.UserUpdateDto;
import com.techcrushers.nishpachhya.entity.Consultancy;
import com.techcrushers.nishpachhya.entity.Student;
import com.techcrushers.nishpachhya.entity.University;
import com.techcrushers.nishpachhya.entity.User;
import com.techcrushers.nishpachhya.exception.NotFoundException;
import com.techcrushers.nishpachhya.mapper.UserMapper;
import com.techcrushers.nishpachhya.repository.UserRepository;
import com.techcrushers.nishpachhya.service.UserService;
import com.techcrushers.nishpachhya.service.StorageService;
import com.techcrushers.nishpachhya.enums.Role;
import com.techcrushers.nishpachhya.enums.FileType;
import lombok.RequiredArgsConstructor;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final StorageService storageService;

    @Override
    @Transactional
    public UserDto registerUser(UserRegistrationDto registrationDto, MultipartFile profilePicture) {
        User user = createUserEntity(registrationDto);

        user.setFirstName(registrationDto.firstName());
        user.setMiddleName(registrationDto.middleName());
        user.setLastName(registrationDto.lastName());
        user.setEmail(registrationDto.email());
        user.setPassword(passwordEncoder.encode(registrationDto.password()));
        user.setRole(registrationDto.role());
        user.setActive(registrationDto.role() != Role.CONSULTANCY);
        user.setEmailVerified(false);

        if (profilePicture != null && !profilePicture.isEmpty()) {
            String url = storageService.uploadFile(profilePicture, FileType.PROFILE_PICTURE);
            user.setProfilePictureUrl(url);
        }

        User savedUser = userRepository.save(user);
        return userMapper.mapToDto(savedUser);
    }

    private User createUserEntity(UserRegistrationDto dto) {
        if (dto.role() == null) {
            return new User();
        }

        switch (dto.role()) {
            case STUDENT:
                Student student = new Student();
                student.setGpa(dto.gpa());
                student.setIeltsScore(dto.ieltsScore());
                student.setFieldOfInterest(dto.fieldOfInterest());
                student.setAnnualBudget(dto.annualBudget());
                return student;

            case UNIVERSITY:
                University university = new University();
                university.setCountry(dto.country());
                university.setMinGpaRequired(dto.minGpaRequired());
                university.setAverageTuitionFee(dto.averageTuitionFee());
                university.setWebsiteUrl(dto.websiteUrl());
                return university;
            case CONSULTANCY:
                Consultancy consultancy = new Consultancy();
                consultancy.setPanNumber(dto.panNumber());
                consultancy.setMoeCertified(dto.isMoeCertified() != null ? dto.isMoeCertified() : false);
                consultancy.setAddress(dto.address());
                consultancy.setContactNumber(dto.contactNumber());
                return consultancy;
            default:
                return new User();
        }
    }

    @Override
    @Transactional
    public UserDto updateUser(int id, UserUpdateDto updateDto, MultipartFile profilePicture) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User", "not found with id: " + id));

        // Update common fields
        if (updateDto.firstName() != null)
            user.setFirstName(updateDto.firstName());
        if (updateDto.middleName() != null)
            user.setMiddleName(updateDto.middleName());
        if (updateDto.lastName() != null)
            user.setLastName(updateDto.lastName());
        if (updateDto.profilePictureUrl() != null)
            user.setProfilePictureUrl(updateDto.profilePictureUrl());

        if (profilePicture != null && !profilePicture.isEmpty()) {
            // Delete old profile picture if exists
            if (user.getProfilePictureUrl() != null) {
                storageService.deleteFile(user.getProfilePictureUrl());
            }
            String url = storageService.uploadFile(profilePicture, FileType.PROFILE_PICTURE);
            user.setProfilePictureUrl(url);
        }

        // Update role-specific fields
        if (user instanceof Student student) {
            if (updateDto.gpa() != null)
                student.setGpa(updateDto.gpa());
            if (updateDto.ieltsScore() != null)
                student.setIeltsScore(updateDto.ieltsScore());
            if (updateDto.fieldOfInterest() != null)
                student.setFieldOfInterest(updateDto.fieldOfInterest());
            if (updateDto.annualBudget() != null)
                student.setAnnualBudget(updateDto.annualBudget());
            if (updateDto.transcriptUrl() != null)
                student.setTranscriptUrl(updateDto.transcriptUrl());
            if (updateDto.visaProofUrl() != null)
                student.setVisaProofUrl(updateDto.visaProofUrl());
        } else if (user instanceof University university) {
            if (updateDto.country() != null)
                university.setCountry(updateDto.country());
            if (updateDto.minGpaRequired() != null)
                university.setMinGpaRequired(updateDto.minGpaRequired());
            if (updateDto.averageTuitionFee() != null)
                university.setAverageTuitionFee(updateDto.averageTuitionFee());
            if (updateDto.websiteUrl() != null)
                university.setWebsiteUrl(updateDto.websiteUrl());
        } else if (user instanceof Consultancy consultancy) {
            if (updateDto.panNumber() != null)
                consultancy.setPanNumber(updateDto.panNumber());
            if (updateDto.isMoeCertified() != null)
                consultancy.setMoeCertified(updateDto.isMoeCertified());
            if (updateDto.address() != null)
                consultancy.setAddress(updateDto.address());
            if (updateDto.contactNumber() != null)
                consultancy.setContactNumber(updateDto.contactNumber());
            if (updateDto.panDocumentUrl() != null)
                consultancy.setPanDocumentUrl(updateDto.panDocumentUrl());
            if (updateDto.moeDocumentUrl() != null)
                consultancy.setMoeDocumentUrl(updateDto.moeDocumentUrl());
            if (updateDto.guidanceVideoUrl() != null)
                consultancy.setGuidanceVideoUrl(updateDto.guidanceVideoUrl());
        }

        User updatedUser = userRepository.save(user);
        return userMapper.mapToDto(updatedUser);
    }

    @Override
    public Page<UserDto> getAllUsers(String search, Role role, Pageable pageable) {
        Page<User> usersPage;
        if (search != null && !search.trim().isEmpty()) {
            usersPage = userRepository.searchUsers(search, role, pageable);
        } else if (role != null) {
            usersPage = userRepository.findByRole(role, pageable);
        } else {
            usersPage = userRepository.findAll(pageable);
        }
        return usersPage.map(userMapper::mapToDto);
    }

    @Override
    public UserDto getUserById(int id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User", "not found with id: " + id));
        return userMapper.mapToDto(user);
    }

    @Override
    public UserDto getMyProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User", "not found with email: " + email));
        return userMapper.mapToDto(user);
    }

    @Override
    public void deleteUser(int id) {
        if (!userRepository.existsById(id)) {
            throw new NotFoundException("User", "not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public UserDto uploadUserDocument(MultipartFile file, FileType fileType) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("User not authenticated");
        }
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("User", "not found with email: " + email));

        String url = storageService.uploadFile(file, fileType);

        switch (fileType) {
            case PROFILE_PICTURE:
                if (user.getProfilePictureUrl() != null) {
                    storageService.deleteFile(user.getProfilePictureUrl());
                }
                user.setProfilePictureUrl(url);
                break;
            case TRANSCRIPT:
                if (user instanceof Student student) {
                    if (student.getTranscriptUrl() != null) {
                        storageService.deleteFile(student.getTranscriptUrl());
                    }
                    student.setTranscriptUrl(url);
                }
                break;
            case VISA_PROOF:
                if (user instanceof Student student) {
                    if (student.getVisaProofUrl() != null) {
                        storageService.deleteFile(student.getVisaProofUrl());
                    }
                    student.setVisaProofUrl(url);
                }
                break;
            case PAN_DOC:
                if (user instanceof Consultancy consultancy) {
                    if (consultancy.getPanDocumentUrl() != null) {
                        storageService.deleteFile(consultancy.getPanDocumentUrl());
                    }
                    consultancy.setPanDocumentUrl(url);
                }
                break;
            case MOE_DOC:
                if (user instanceof Consultancy consultancy) {
                    if (consultancy.getMoeDocumentUrl() != null) {
                        storageService.deleteFile(consultancy.getMoeDocumentUrl());
                    }
                    consultancy.setMoeDocumentUrl(url);
                }
                break;
            case GUIDANCE_VIDEO:
                if (user instanceof Consultancy consultancy) {
                    if (consultancy.getGuidanceVideoUrl() != null) {
                        storageService.deleteFile(consultancy.getGuidanceVideoUrl());
                    }
                    consultancy.setGuidanceVideoUrl(url);
                }
                break;
            default:
                break;
        }

        User savedUser = userRepository.save(user);
        return userMapper.mapToDto(savedUser);
    }

}
