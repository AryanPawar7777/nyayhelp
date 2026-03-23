package com.nyayhelp.lawyerservice.repository;

import com.nyayhelp.lawyerservice.model.Lawyer;
import com.nyayhelp.lawyerservice.model.VerificationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface LawyerRepository extends JpaRepository<Lawyer, Long> {

    Optional<Lawyer> findByEmail(String email);

    Optional<Lawyer> findByBarCouncilId(String barCouncilId);

    @Query("""
           SELECT l
           FROM Lawyer l
           WHERE (:specialization IS NULL OR LOWER(l.specialization) LIKE LOWER(CONCAT('%', :specialization, '%')))
             AND (:location IS NULL OR LOWER(l.location) LIKE LOWER(CONCAT('%', :location, '%')))
             AND (:status IS NULL OR l.verificationStatus = :status)
           """)
    Page<Lawyer> searchLawyers(String specialization,
                               String location,
                               VerificationStatus status,
                               Pageable pageable);
}
