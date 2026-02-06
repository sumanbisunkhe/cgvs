package com.techcrushers.nishpachhya.config;

import com.techcrushers.nishpachhya.entity.User;
import com.techcrushers.nishpachhya.enums.Role;
import com.techcrushers.nishpachhya.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initializeData() {
        return args -> {
            createSuperAdminIfNotExists();
        };
    }

    private void createSuperAdminIfNotExists() {
        String superAdminEmail = "superadmin@nishpachhya.com";

        if (userRepository.findByEmail(superAdminEmail).isEmpty()) {
            User superAdmin = new User();
            superAdmin.setFirstName("Super");
            superAdmin.setLastName("Admin");
            superAdmin.setEmail(superAdminEmail);
            superAdmin.setPassword(passwordEncoder.encode("SuperAdmin@123"));
            superAdmin.setRole(Role.SUPER_ADMIN);
            superAdmin.setActive(true);
            superAdmin.setEmailVerified(true);

            userRepository.save(superAdmin);

            log.info("=================================================");
            log.info("SUPER ADMIN CREATED SUCCESSFULLY");
            log.info("Email: {}", superAdminEmail);
            log.info("Password: SuperAdmin@123");
            log.info("PLEASE CHANGE THE PASSWORD AFTER FIRST LOGIN!");
            log.info("=================================================");
        } else {
            log.info("Super Admin already exists. Skipping creation.");
        }
    }
}
