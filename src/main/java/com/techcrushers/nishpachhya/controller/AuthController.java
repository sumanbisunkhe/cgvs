package com.techcrushers.nishpachhya.controller;

import com.techcrushers.nishpachhya.dto.*;
import com.techcrushers.nishpachhya.enums.Role;
import com.techcrushers.nishpachhya.exception.EmailNotVerifiedException;
import com.techcrushers.nishpachhya.exception.NotFoundException;
import com.techcrushers.nishpachhya.exception.UnauthorizedException;
import com.techcrushers.nishpachhya.mapper.UserMapper;
import com.techcrushers.nishpachhya.repository.UserRepository;
import com.techcrushers.nishpachhya.security.JwtService;
import com.techcrushers.nishpachhya.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import org.springframework.security.authentication.AuthenticationManager;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Objects;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final UserService userService;
    private final UserMapper userMapper;

    @PostMapping(value = "/sign-up", consumes = { "multipart/form-data" })
    public ResponseEntity<ApiResponse<UserDto>> registerUser(
            @RequestPart("data") UserRegistrationDto registrationDto,
            @RequestPart(value = "profilePicture", required = false) MultipartFile profilePicture,
            Authentication authentication) {

        // Check if trying to create ADMIN or SUPER_ADMIN
        if (registrationDto.role() == Role.ADMIN ||
                registrationDto.role() == Role.SUPER_ADMIN) {

            // If not authenticated or not SUPER_ADMIN, deny access
            if (authentication == null || !authentication.isAuthenticated() ||
                    authentication.getAuthorities().stream()
                            .noneMatch(auth -> Objects.equals(auth.getAuthority(), "ROLE_SUPER_ADMIN"))) {
                throw new UnauthorizedException(
                        "Only SUPER_ADMIN can create ADMIN or SUPER_ADMIN users");
            }
        }

        String user = "";

        if (registrationDto.role() == Role.ADMIN) {
            user = "Admin";
        } else if (registrationDto.role() == Role.STUDENT) {
            user = "Student";
        } else if (registrationDto.role() == Role.SUPER_ADMIN) {
            user = "Super Admin";
        } else if (registrationDto.role() == Role.CONSULTANCY) {
            user = "Consultancy";
        } else if (registrationDto.role() == Role.UNIVERSITY) {
            user = "University";
        }

        UserDto createdUser = userService.registerUser(registrationDto, profilePicture);

        return ResponseEntity.status(HttpStatus.CREATED).body(

                ApiResponse.<UserDto>builder()
                        .success(true)
                        .message(user + "registered successfully")
                        .data(createdUser)
                        .status(HttpStatus.CREATED)
                        .timestamp(LocalDateTime.now())
                        .build());
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponseDto>> login(
            @RequestBody LoginRequestDto loginRequest) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.email(),
                        loginRequest.password()));

        var user = userRepository.findByEmail(loginRequest.email())
                .orElseThrow(() -> new NotFoundException("User", "not found"));

        if (!user.isEmailVerified()) {
            throw new EmailNotVerifiedException("You email is not verified.Verify it to login.");
        }

        // Use UserMapper to convert entity to DTO
        UserDto userDto = userMapper.mapToDto(user);

        var jwtToken = jwtService.generateToken(new User(
                user.getEmail(),
                user.getPassword(),
                Collections
                        .singletonList(new SimpleGrantedAuthority(
                                "ROLE_" + user.getRole().name()))));

        // JWT expiration from service
        long expiresIn = jwtService.getExpirationTime();

        AuthResponseDto responseDto = AuthResponseDto.builder()
                .token(jwtToken)
                .expiresIn(expiresIn)
                .user(userDto)
                .build();

        return ResponseEntity.ok(ApiResponse.success("Login successful", responseDto));
    }
}
