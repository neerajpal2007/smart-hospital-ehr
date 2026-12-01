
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
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository repository;
    private final SecureRandom secureRandom = new SecureRandom();
    private final long expirationDays;

    public RefreshTokenService(
        RefreshTokenRepository repository,
        @Value("${app.jwt.refresh-expiration-days:7}")
        long expirationDays
    ) {
        this.repository = repository;
        this.expirationDays = expirationDays;
    }

    @Transactional
    public String create(User user) {

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        String rawToken = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);

        RefreshToken entity = new RefreshToken();
        entity.setUser(user);
        entity.setTokenHash(hash(rawToken));
        entity.setExpiresAt(
            Instant.now().plus(expirationDays, ChronoUnit.DAYS)
        );

        repository.save(entity);

        return rawToken;
    }

    @Transactional
    public User rotate(String rawToken) {

        RefreshToken oldToken = repository
            .findByTokenHash(hash(rawToken))
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid refresh token"
            ));

        if (oldToken.isRevoked() || oldToken.isExpired()) {
            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Refresh token expired or revoked"
            );
        }

        User user = oldToken.getUser();

        if (!user.isEnabled()) {
            oldToken.revoke();

            throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Account is disabled"
            );
        }

        oldToken.revoke();

        return user;
    }

    @Transactional
    public void revoke(String rawToken) {

        repository.findByTokenHash(hash(rawToken))
            .ifPresent(RefreshToken::revoke);
    }

    private String hash(String token) {

        try {
            MessageDigest digest =
                MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = digest.digest(
                token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hashedBytes);

        } catch (Exception exception) {
            throw new IllegalStateException(
                "Unable to hash refresh token",
                exception
            );
        }
    }
}
