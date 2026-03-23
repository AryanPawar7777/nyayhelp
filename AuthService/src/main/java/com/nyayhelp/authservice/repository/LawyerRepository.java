package com.nyayhelp.authservice.repository;

import com.nyayhelp.authservice.model.Lawyer;
import com.nyayhelp.authservice.model.VerificationStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LawyerRepository extends JpaRepository<Lawyer, Long> {
    Optional<Lawyer> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByBarCouncilId(String barCouncilId);
    List<Lawyer> findByVerificationStatus(VerificationStatus status);
}