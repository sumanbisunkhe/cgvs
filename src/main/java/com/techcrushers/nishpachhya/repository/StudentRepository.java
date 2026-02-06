package com.techcrushers.nishpachhya.repository;

import com.techcrushers.nishpachhya.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Integer> {
    List<Student> findByIsEmailVerifiedTrue();

    List<Student> findByIsEmailVerifiedTrueAndIsActiveTrue();

    List<Student> findByVisaVerificationStatus(com.techcrushers.nishpachhya.enums.VerificationStatus status);
}
