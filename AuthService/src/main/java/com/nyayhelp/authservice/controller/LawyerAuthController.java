package com.nyayhelp.authservice.controller;

import com.nyayhelp.authservice.dto.RegisterLawyerRequest;
import com.nyayhelp.authservice.model.Lawyer;
import com.nyayhelp.authservice.repository.LawyerRepository;
import com.nyayhelp.authservice.repository.RoleRepository;
import com.nyayhelp.authservice.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/lawyer")
@RequiredArgsConstructor
public class LawyerAuthController {

    private final LawyerRepository lawyerRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;

    // ----------------------------------------------------
    // 1️⃣ Lawyer Registration
    // ----------------------------------------------------
    @PostMapping("/register")
    public ResponseEntity<?> registerLawyer(@RequestBody RegisterLawyerRequest request) {

        if (lawyerRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body("Email already registered");
        }

        if (request.getBarCouncilId() == null || request.getBarCouncilId().isEmpty()) {
            return ResponseEntity.badRequest().body("Bar Council ID is required for verification");
        }

        Lawyer lawyer = new Lawyer();
        lawyer.setFullName(request.getFullName());
        lawyer.setEmail(request.getEmail());
        lawyer.setPhone(request.getPhone());
        lawyer.setSpecialization(request.getSpecialization());
        lawyer.setExperience(request.getExperience());
        lawyer.setLocation(request.getLocation());
        lawyer.setBarCouncilId(request.getBarCouncilId());
        lawyer.setPassword(passwordEncoder.encode(request.getPassword()));
        lawyer.setRole(roleRepository.findByRoleName("ROLE_LAWYER").orElse(null));

        lawyerRepository.save(lawyer);

        return ResponseEntity.ok("Lawyer registered successfully");
    }

    // ----------------------------------------------------
    // 2️⃣ Get Lawyer by ID
    // ----------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<?> getLawyer(@PathVariable Long id) {
        return lawyerRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ----------------------------------------------------
    // 3️⃣ STEP E — Upload Lawyer Verification Document
    // ----------------------------------------------------
    @PostMapping("/upload-document")
    public ResponseEntity<?> uploadLawyerDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("email") String email) {

        try {
            Lawyer lawyer = lawyerRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Lawyer not found"));

            // Save file to uploads folder
            String fileUrl = fileStorageService.saveFile(file);

            // Store path in lawyer record
            lawyer.setDocumentUrl(fileUrl);
            lawyerRepository.save(lawyer);

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Document uploaded successfully",
                            "fileUrl", fileUrl
                    )
            );

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Upload failed: " + e.getMessage());
        }
    }
}
