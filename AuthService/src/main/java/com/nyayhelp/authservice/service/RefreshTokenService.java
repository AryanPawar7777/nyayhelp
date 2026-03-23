package com.nyayhelp.authservice.service;

import com.nyayhelp.authservice.model.RefreshToken;
import com.nyayhelp.authservice.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    // Create a new refresh token for a user
    public RefreshToken createRefreshToken(String email) {

        // remove old tokens for this user
        refreshTokenRepository.deleteByEmail(email);

        RefreshToken refreshToken = RefreshToken.builder()
                .email(email)
                .token(UUID.randomUUID().toString()) // generate random string
                .expiryDate(Instant.now().plusSeconds(30 * 24 * 60 * 60)) // 30 days
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    // Validate refresh token
    public boolean validateRefreshToken(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElse(null);

        if (refreshToken == null) return false;
        return !refreshToken.getExpiryDate().isBefore(Instant.now());
    }

    // Extract email from refresh token
    public String extractEmail(String token) {
        return refreshTokenRepository.findByToken(token)
                .map(RefreshToken::getEmail)
                .orElse(null);
    }
}
