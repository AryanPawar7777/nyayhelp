package com.nyayhelp.lawyerservice.controller;

import com.nyayhelp.lawyerservice.dto.*;
import com.nyayhelp.lawyerservice.service.LawyerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lawyers")
@RequiredArgsConstructor
public class LawyerController {

    private final LawyerService lawyerService;

    // Optional: registration from here (mostly for testing when AuthService not used)
    @PostMapping
    public ResponseEntity<LawyerResponse> register(@Valid @RequestBody RegisterLawyerRequest request) {
        LawyerResponse response = lawyerService.register(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LawyerResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(lawyerService.getById(id));
    }

    @GetMapping
    public ResponseEntity<Page<LawyerResponse>> search(
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) String location,
            @RequestParam(defaultValue = "true") boolean verifiedOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<LawyerResponse> result = lawyerService.search(
                specialization,
                location,
                verifiedOnly,
                page,
                size
        );
        return ResponseEntity.ok(result);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<LawyerResponse> updateProfile(
            @PathVariable Long id,
            @RequestBody UpdateLawyerProfileRequest request
    ) {
        return ResponseEntity.ok(lawyerService.updateProfile(id, request));
    }

    // For admin usage – can be called from AdminService or directly during migration
    @PatchMapping("/{id}/verification-status")
    public ResponseEntity<LawyerResponse> updateVerificationStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateVerificationStatusRequest request
    ) {
        return ResponseEntity.ok(lawyerService.updateVerificationStatus(id, request));
    }
}
