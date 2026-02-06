package com.techcrushers.nishpachhya.service;

import com.techcrushers.nishpachhya.dto.UserDto;
import com.techcrushers.nishpachhya.dto.UserRegistrationDto;
import com.techcrushers.nishpachhya.dto.UserUpdateDto;
import com.techcrushers.nishpachhya.enums.Role;
import com.techcrushers.nishpachhya.enums.FileType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.web.multipart.MultipartFile;

public interface UserService {
    UserDto registerUser(UserRegistrationDto registrationDto, MultipartFile profilePicture);

    UserDto updateUser(int id, UserUpdateDto updateDto, MultipartFile profilePicture);

    Page<UserDto> getAllUsers(String search, Role role, Pageable pageable);

    UserDto getUserById(int id);

    UserDto getMyProfile();

    void deleteUser(int id);

    UserDto uploadUserDocument(MultipartFile file, FileType fileType);
}
