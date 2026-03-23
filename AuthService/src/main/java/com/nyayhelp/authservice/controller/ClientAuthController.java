package com.nyayhelp.authservice.controller;


import com.nyayhelp.authservice.model.Client;
import com.nyayhelp.authservice.dto.RegisterClientRequest;
import com.nyayhelp.authservice.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/client")
public class ClientAuthController {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

  @PostMapping("/register")
public ResponseEntity<?> registerClient(@RequestBody RegisterClientRequest request) {
    if (clientRepository.existsByEmail(request.getEmail())) {
        return ResponseEntity.badRequest().body("Email already registered");
    }

    Client client = new Client();
    client.setFullName(request.getFullName());
    client.setEmail(request.getEmail());
    client.setPhone(request.getPhone());
    client.setLocation(request.getLocation());
    client.setPassword(passwordEncoder.encode(request.getPassword()));
    
    clientRepository.save(client);
    return ResponseEntity.ok("Client registered successfully");
}

    @GetMapping("/{id}")
    public ResponseEntity<?> getClient(@PathVariable Long id) {
        return clientRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
