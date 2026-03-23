package com.nyayhelp.authservice.service;

import com.nyayhelp.authservice.dto.AuthResponse;
import com.nyayhelp.authservice.dto.LoginRequest;
import com.nyayhelp.authservice.dto.RegisterLawyerRequest;
import com.nyayhelp.authservice.model.Lawyer;
import com.nyayhelp.authservice.model.Role;
import com.nyayhelp.authservice.model.VerificationStatus;
import com.nyayhelp.authservice.repository.LawyerRepository;
import com.nyayhelp.authservice.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LawyerAuthService {

    private final LawyerRepository lawyerRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterLawyerRequest request) {

        if (lawyerRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }

        if (lawyerRepository.existsByBarCouncilId(request.getBarCouncilId())) {
            throw new RuntimeException("Bar Council ID already in use!");
        }

        Role lawyerRole = roleRepository.findByRoleName("ROLE_LAWYER")
                .orElseThrow(() -> new RuntimeException("Lawyer role not found in DB"));

        Lawyer lawyer = new Lawyer();
        lawyer.setFullName(request.getFullName());
        lawyer.setEmail(request.getEmail());
        lawyer.setPhone(request.getPhone());
        lawyer.setSpecialization(request.getSpecialization());
        lawyer.setExperience(request.getExperience());
        lawyer.setLocation(request.getLocation());
        lawyer.setBarCouncilId(request.getBarCouncilId());
        lawyer.setPassword(passwordEncoder.encode(request.getPassword()));

        // NEW FIELDS
        lawyer.setVerificationStatus(VerificationStatus.PENDING);
        lawyer.setVerifiedAt(null);
        lawyer.setVerifiedByAdminId(null);

        lawyer.setRole(lawyerRole);

        lawyerRepository.save(lawyer);

        String token = jwtService.generateToken(lawyer.getEmail());
        return new AuthResponse(token, "LAWYER");
    }

    public AuthResponse login(LoginRequest request) {

        Lawyer lawyer = lawyerRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Lawyer not found"));

        if (!passwordEncoder.matches(request.getPassword(), lawyer.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtService.generateToken(lawyer.getEmail());
        return new AuthResponse(token, "LAWYER");
    }
}
