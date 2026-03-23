package com.nyayhelp.lawyerservice.service;

import com.nyayhelp.lawyerservice.dto.*;
import com.nyayhelp.lawyerservice.model.Lawyer;
import com.nyayhelp.lawyerservice.model.VerificationStatus;
import com.nyayhelp.lawyerservice.repository.LawyerRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class LawyerService {

    private final LawyerRepository lawyerRepository;

    // For testing / internal use – real registration still comes from AuthService
    public LawyerResponse register(RegisterLawyerRequest request) {
        if (lawyerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        if (lawyerRepository.findByBarCouncilId(request.getBarCouncilId()).isPresent()) {
            throw new IllegalArgumentException("Bar Council ID already registered");
        }

        Lawyer lawyer = Lawyer.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .specialization(request.getSpecialization())
                .experience(request.getExperience())
                .location(request.getLocation())
                .barCouncilId(request.getBarCouncilId())
                .verified(false)
                .verificationStatus(VerificationStatus.PENDING)
                .build();

        Lawyer saved = lawyerRepository.save(lawyer);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public LawyerResponse getById(Long id) {
        Lawyer lawyer = lawyerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lawyer not found with id: " + id));
        return toResponse(lawyer);
    }

    @Transactional(readOnly = true)
    public Page<LawyerResponse> search(
            String specialization,
            String location,
            boolean verifiedOnly,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fullName").ascending());
        VerificationStatus statusFilter = verifiedOnly ? VerificationStatus.APPROVED : null;

        Page<Lawyer> lawyers = lawyerRepository.searchLawyers(
                emptyToNull(specialization),
                emptyToNull(location),
                statusFilter,
                pageable
        );

        return lawyers.map(this::toResponse);
    }

    public LawyerResponse updateProfile(Long id, UpdateLawyerProfileRequest request) {
        Lawyer lawyer = lawyerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lawyer not found with id: " + id));

        if (request.getFullName() != null) lawyer.setFullName(request.getFullName());
        if (request.getPhone() != null) lawyer.setPhone(request.getPhone());
        if (request.getSpecialization() != null) lawyer.setSpecialization(request.getSpecialization());
        if (request.getExperience() != null) lawyer.setExperience(request.getExperience());
        if (request.getLocation() != null) lawyer.setLocation(request.getLocation());

        Lawyer saved = lawyerRepository.save(lawyer);
        return toResponse(saved);
    }

    public LawyerResponse updateVerificationStatus(Long id, UpdateVerificationStatusRequest request) {
        Lawyer lawyer = lawyerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lawyer not found with id: " + id));

        lawyer.setVerificationStatus(request.getVerificationStatus());
        lawyer.setVerified(request.getVerificationStatus() == VerificationStatus.APPROVED);
        lawyer.setVerifiedAt(LocalDateTime.now());
        lawyer.setVerifiedByAdminId(request.getAdminId());

        Lawyer saved = lawyerRepository.save(lawyer);
        return toResponse(saved);
    }

    private LawyerResponse toResponse(Lawyer l) {
        return LawyerResponse.builder()
                .id(l.getId())
                .fullName(l.getFullName())
                .email(l.getEmail())
                .phone(l.getPhone())
                .specialization(l.getSpecialization())
                .experience(l.getExperience())
                .location(l.getLocation())
                .barCouncilId(l.getBarCouncilId())
                .verified(l.getVerified())
                .verificationStatus(l.getVerificationStatus())
                .documentUrl(l.getDocumentUrl())
                .build();
    }

    private String emptyToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
}