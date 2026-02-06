package com.techcrushers.nishpachhya.repository;

import com.techcrushers.nishpachhya.entity.University;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UniversityRepository extends JpaRepository<University, Integer> {
    List<University> findByIsEmailVerifiedTrue();

    List<University> findByIsEmailVerifiedTrueAndIsActiveTrue();
}
