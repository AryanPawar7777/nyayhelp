package com.nyayhelp.authservice.controller;


import com.nyayhelp.authservice.dto.LoginRequest;
import com.nyayhelp.authservice.model.Admin;
import com.nyayhelp.authservice.model.Client;
import com.nyayhelp.authservice.model.Lawyer;
import com.nyayhelp.authservice.model.RefreshToken;
import com.nyayhelp.authservice.repository.AdminRepository;
import com.nyayhelp.authservice.repository.ClientRepository;
import com.nyayhelp.authservice.repository.LawyerRepository;
import com.nyayhelp.authservice.service.JwtService;
import com.nyayhelp.authservice.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final ClientRepository clientRepository;
    private final LawyerRepository lawyerRepository;
    private final AdminRepository adminRepository;

    // --------------------------------------------------------
    // 1️⃣ LOGIN — Returns Access + Refresh Token
    // --------------------------------------------------------
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String email = authentication.getName();
        String accessToken = jwtService.generateToken(email);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(email);

        return ResponseEntity.ok(
                Map.of(
                        "accessToken", accessToken,
                        "refreshToken", refreshToken.getToken(),
                        "role", authentication.getAuthorities().iterator().next().getAuthority()
                )
        );
    }

    // --------------------------------------------------------
    // 2️⃣ /auth/me — Get Logged-in User Details
    // --------------------------------------------------------
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Not authenticated");
        }

        String email = authentication.getName();
        String role = authentication.getAuthorities().iterator().next().getAuthority();

        // --- ADMIN ---
        Admin admin = adminRepository.findByEmail(email).orElse(null);
        if (admin != null) {
            return ResponseEntity.ok(
                    Map.of(
                            "id", admin.getId(),
                            "email", admin.getEmail(),
                            "fullName", admin.getFullName(),
                            "role", role
                    )
            );
        }

        // --- CLIENT ---
        Client client = clientRepository.findByEmail(email).orElse(null);
        if (client != null) {
            return ResponseEntity.ok(
                    Map.of(
                            "id", client.getId(),
                            "email", client.getEmail(),
                            "fullName", client.getFullName(),
                            "role", role
                    )
            );
        }

        // --- LAWYER ---
        Lawyer lawyer = lawyerRepository.findByEmail(email).orElse(null);
        if (lawyer != null) {
            return ResponseEntity.ok(
                    Map.of(
                            "id", lawyer.getId(),
                            "email", lawyer.getEmail(),
                            "fullName", lawyer.getFullName(),
                            "specialization", lawyer.getSpecialization(),
                            "verificationStatus", lawyer.getVerificationStatus().name(),
                            "role", role
                    )
            );
        }

        return ResponseEntity.badRequest().body("User not found");
    }

    // --------------------------------------------------------
    // 3️⃣ /auth/validate — Token Validation for Microservices
    // --------------------------------------------------------
    @GetMapping("/validate")
    public ResponseEntity<?> validateToken(@RequestParam String token) {

        boolean isValid = jwtService.validateToken(token);

        if (!isValid) {
            return ResponseEntity.ok(Map.of(
                    "valid", false,
                    "message", "Invalid or expired token"
            ));
        }

        String email = jwtService.extractUsername(token);
        String role = "UNKNOWN";
        Object details = null;

        Admin admin = adminRepository.findByEmail(email).orElse(null);
        if (admin != null) {
            role = "ROLE_ADMIN";
            details = Map.of(
                    "id", admin.getId(),
                    "email", admin.getEmail(),
                    "fullName", admin.getFullName()
            );
        }

        Client client = clientRepository.findByEmail(email).orElse(null);
        if (client != null) {
            role = "ROLE_CLIENT";
            details = Map.of(
                    "id", client.getId(),
                    "email", client.getEmail(),
                    "fullName", client.getFullName()
            );
        }

        Lawyer lawyer = lawyerRepository.findByEmail(email).orElse(null);
        if (lawyer != null) {
            role = "ROLE_LAWYER";
            details = Map.of(
                    "id", lawyer.getId(),
                    "email", lawyer.getEmail(),
                    "fullName", lawyer.getFullName(),
                    "specialization", lawyer.getSpecialization(),
                    "verificationStatus", lawyer.getVerificationStatus().name()
            );
        }

        return ResponseEntity.ok(
                Map.of(
                        "valid", true,
                        "email", email,
                        "role", role,
                        "details", details
                )
        );
    }

    // --------------------------------------------------------
    // 4️⃣ /auth/refresh — Get New Access Token
    // --------------------------------------------------------
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshAccessToken(@RequestParam String refreshToken) {

        boolean isValid = refreshTokenService.validateRefreshToken(refreshToken);

        if (!isValid) {
            return ResponseEntity.status(403).body("Invalid or expired refresh token");
        }

        String email = refreshTokenService.extractEmail(refreshToken);
        String newAccessToken = jwtService.generateToken(email);

        return ResponseEntity.ok(
                Map.of(
                        "accessToken", newAccessToken,
                        "refreshToken", refreshToken
                )
        );
    }
}
