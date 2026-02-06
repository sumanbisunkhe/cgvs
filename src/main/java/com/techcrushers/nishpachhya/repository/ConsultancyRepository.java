package com.techcrushers.nishpachhya.repository;

import com.techcrushers.nishpachhya.entity.Consultancy;
import com.techcrushers.nishpachhya.enums.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsultancyRepository extends JpaRepository<Consultancy, Integer> {
    List<Consultancy> findByVerificationStatus(VerificationStatus status);

    java.util.Optional<Consultancy> findByEmail(String email);
}
