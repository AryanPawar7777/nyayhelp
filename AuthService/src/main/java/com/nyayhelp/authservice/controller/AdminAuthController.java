package com.nyayhelp.authservice.controller;

import com.nyayhelp.authservice.dto.AuthResponse;
import com.nyayhelp.authservice.dto.LoginRequest;
import com.nyayhelp.authservice.dto.RegisterClientRequest;
import com.nyayhelp.authservice.model.Lawyer;
import com.nyayhelp.authservice.model.VerificationStatus;
import com.nyayhelp.authservice.repository.LawyerRepository;
import com.nyayhelp.authservice.service.AdminAuthService;
import com.nyayhelp.authservice.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;
    private final LawyerRepository lawyerRepository;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // -------------------------------------
    // 1️⃣ ADMIN REGISTRATION
    // -------------------------------------
    @PostMapping("/register")
    public ResponseEntity<?> registerAdmin(@RequestBody RegisterClientRequest request) {
        AuthResponse response = adminAuthService.registerAdmin(request);
        return ResponseEntity.ok(response);
    }

    // -------------------------------------
    // 2️⃣ ADMIN LOGIN
    // -------------------------------------
    @PostMapping("/login")
    public ResponseEntity<?> loginAdmin(@RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtService.generateToken(authentication.getName());

        return ResponseEntity.ok(new AuthResponse(token, "ADMIN"));
    }

    // -------------------------------------
    // 3️⃣ GET PENDING LAWYERS
    // -------------------------------------
    @GetMapping("/lawyers/pending")
    public ResponseEntity<?> getPendingLawyers() {
        List<Lawyer> pendingList =
                lawyerRepository.findByVerificationStatus(VerificationStatus.PENDING);
        return ResponseEntity.ok(pendingList);
    }

    // -------------------------------------
    // 4️⃣ APPROVE LAWYER
    // -------------------------------------
    @PostMapping("/lawyers/{id}/verify")
    public ResponseEntity<?> verifyLawyer(@PathVariable Long id) {
        Lawyer lawyer = lawyerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lawyer not found"));

        lawyer.setVerificationStatus(VerificationStatus.APPROVED);
        lawyer.setVerifiedAt(LocalDateTime.now());

        // TODO: extract admin ID from JWT later
        lawyer.setVerifiedByAdminId(1L);

        lawyerRepository.save(lawyer);

        return ResponseEntity.ok("Lawyer verified successfully");
    }

    // -------------------------------------
    // 5️⃣ REJECT LAWYER
    // -------------------------------------
    @PostMapping("/lawyers/{id}/reject")
    public ResponseEntity<?> rejectLawyer(
            @PathVariable Long id,
            @RequestParam(required = false) String reason) {

        Lawyer lawyer = lawyerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lawyer not found"));

        lawyer.setVerificationStatus(VerificationStatus.REJECTED);
        lawyer.setVerifiedAt(LocalDateTime.now());
        lawyer.setVerifiedByAdminId(1L);

        lawyerRepository.save(lawyer);

        return ResponseEntity.ok("Lawyer rejected" +
                (reason != null ? ": " + reason : ""));
    }
}
