package com.nyayhelp.authservice.service;

import com.nyayhelp.authservice.dto.AuthResponse;
import com.nyayhelp.authservice.dto.LoginRequest;
import com.nyayhelp.authservice.dto.RegisterClientRequest;
import com.nyayhelp.authservice.model.Client;
import com.nyayhelp.authservice.model.Role;
import com.nyayhelp.authservice.repository.ClientRepository;
import com.nyayhelp.authservice.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClientAuthService {

    private final ClientRepository clientRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponse register(RegisterClientRequest request) {

        if (clientRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered!");
        }

        Role clientRole = roleRepository.findByRoleName("ROLE_CLIENT")
                .orElseThrow(() -> new RuntimeException("Client role not found in DB"));

        Client client = new Client();
        client.setFullName(request.getFullName());
        client.setEmail(request.getEmail());
        client.setPhone(request.getPhone());
        client.setLocation(request.getLocation());
        client.setPassword(passwordEncoder.encode(request.getPassword()));
        client.setRole(clientRole);

        clientRepository.save(client);

        String token = jwtService.generateToken(client.getEmail());
        return new AuthResponse(token, "CLIENT");
    }

    public AuthResponse login(LoginRequest request) {
        Client client = clientRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        if (!passwordEncoder.matches(request.getPassword(), client.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String token = jwtService.generateToken(client.getEmail());
        return new AuthResponse(token, "CLIENT");
    }
}
