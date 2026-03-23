package com.nyayhelp.authservice.service;

import com.nyayhelp.authservice.dto.AuthResponse;
import com.nyayhelp.authservice.dto.RegisterClientRequest; // reuse DTO for simplicity or make Admin DTO
import com.nyayhelp.authservice.model.Admin;
import com.nyayhelp.authservice.model.Role;
import com.nyayhelp.authservice.repository.AdminRepository;
import com.nyayhelp.authservice.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final AdminRepository adminRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse registerAdmin(RegisterClientRequest request) {
        if (adminRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered as admin!");
        }

        Role adminRole = roleRepository.findByRoleName("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("ROLE_ADMIN not found in DB"));

        Admin admin = new Admin();
        admin.setFullName(request.getFullName());
        admin.setEmail(request.getEmail());
        admin.setPhone(request.getPhone());
        admin.setPassword(passwordEncoder.encode(request.getPassword()));
        admin.setRole(adminRole);

        adminRepository.save(admin);

        String token = jwtService.generateToken(admin.getEmail());
        return new AuthResponse(token, "ADMIN");
    }
}
