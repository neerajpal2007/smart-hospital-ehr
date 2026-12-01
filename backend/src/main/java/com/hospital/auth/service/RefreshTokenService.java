
package com.hospital.auth.service;

import com.hospital.user.entity.RefreshToken;
import com.hospital.user.entity.User;
import com.hospital.user.repository.RefreshTokenRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final long expirationMs;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository repository,
            @Value("${app.jwt.refresh-expiration-ms}") long expirationMs) {
        this.repository = repository;
        this.expirationMs = expirationMs;
    }

    @Transactional
    public String create(User user) {

        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        RefreshToken token = new RefreshToken();
        token.setUser(user);
        token.setTokenHash(hash(rawToken));
        token.setExpiresAt(
                Instant.now().plusMillis(expirationMs));

        repository.save(token);

        return rawToken;
    }

    public record RotationResult(User user, String refreshToken) {
    }

    @Transactional
    public RotationResult rotate(String rawToken) {

        RefreshToken oldToken = repository
                .findByTokenHash(hash(rawToken))
                .orElseThrow(() -> invalidToken());

        if (oldToken.isRevoked() ||
                !oldToken.getExpiresAt().isAfter(Instant.now()) ||
                !oldToken.getUser().isEnabled()) {

            throw invalidToken();
        }

        User user = oldToken.getUser();

        oldToken.setRevoked(true);
        repository.save(oldToken);

        String newToken = create(user);

        return new RotationResult(user, newToken);
    }

    @Transactional
    public void revoke(String rawToken) {

        repository.findByTokenHash(hash(rawToken))
                .ifPresent(token -> {
                    token.setRevoked(true);
                    repository.save(token);
                });
    }

    private String hash(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashed = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return java.util.HexFormat.of().formatHex(hashed);

        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Unable to hash refresh token",
                    exception);
        }
    }

    private ResponseStatusException invalidToken() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid or expired refresh token");
    }
}
