
package com.threads.demo.service;

import com.threads.demo.entity.RefreshToken;
import com.threads.demo.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.time.LocalDateTime;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-expiration:604800000}")
    private long refreshExpiration;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    // Generate Refresh Token
    public String createRefreshToken(Long userId) {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String refreshToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        RefreshToken token = new RefreshToken();

        token.setUserId(userId);
        token.setTokenHash(hashToken(refreshToken));
        token.setExpiryDate(
                LocalDateTime.now()
                        .plusSeconds(refreshExpiration / 1000)
        );
        token.setRevoked(false);

        refreshTokenRepository.save(token);

        return refreshToken;
    }

    // Hash Refresh Token using SHA-256
    private String hashToken(String token) {
        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(java.nio.charset.StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new IllegalStateException(
                    "Unable to hash refresh token", e);
        }
    }

    // Verify Refresh Token
    public Long verifyRefreshToken(String refreshToken) {

        String hashedToken = hashToken(refreshToken);

        RefreshToken token = refreshTokenRepository
                .findByTokenHash(hashedToken)
                .orElseThrow(() ->
                        new RuntimeException("Invalid refresh token"));

        if (token.isRevoked()) {
            throw new RuntimeException("Refresh token revoked");
        }

        if (token.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Refresh token expired");
        }

        return token.getUserId();
    }

    // Revoke Refresh Token
    public void revokeRefreshToken(String refreshToken) {

        String hashedToken = hashToken(refreshToken);

        RefreshToken token = refreshTokenRepository
                .findByTokenHash(hashedToken)
                .orElseThrow(() ->
                        new RuntimeException("Invalid refresh token"));

        token.setRevoked(true);

        refreshTokenRepository.save(token);
    }


}
