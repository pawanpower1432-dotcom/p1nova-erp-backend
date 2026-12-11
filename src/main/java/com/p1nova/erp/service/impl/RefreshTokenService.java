package com.p1nova.erp.service.impl;

import com.p1nova.erp.config.JwtProperties;
import com.p1nova.erp.entity.RefreshToken;
import com.p1nova.erp.entity.User;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            JwtProperties jwtProperties) {

        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtProperties = jwtProperties;
    }

    // CREATE REFRESH TOKEN
    @Transactional
    public String createRefreshToken(User user) {

        byte[] randomBytes =
                new byte[jwtProperties.getRefreshTokenLength()];

        secureRandom.nextBytes(randomBytes);

        String rawToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setUser(user);

        refreshToken.setExpiresAt(
                LocalDateTime.now().plusNanos(
                        Math.multiplyExact(
                                jwtProperties.getRefreshExpiration(),
                                1_000_000L
                        )
                )
        );

        refreshTokenRepository.save(refreshToken);

        return rawToken;
    }

    // VALIDATE REFRESH TOKEN WITH REUSE DETECTION
    public RefreshToken validateRefreshToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new BadRequestException(
                    "Refresh token is required");
        }

        if (rawToken.length() > 512) {
            throw new BadRequestException(
                    "Invalid refresh token");
        }

        String tokenHash = hashToken(rawToken);

        RefreshToken storedToken = refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .orElseThrow(() ->
                        new BadRequestException(
                                "Invalid refresh token"));

        // Detect reuse of an already revoked token
        if (storedToken.getRevokedAt() != null) {

            revokeAllUserTokens(storedToken.getUser().getId());

            throw new BadRequestException(
                    "Refresh token reuse detected. All sessions have been revoked."
            );
        }

        // Check expiration
        if (!storedToken.getExpiresAt()
                .isAfter(LocalDateTime.now())) {

            throw new BadRequestException(
                    "Refresh token has expired");
        }

        return storedToken;
    }

    // ROTATE REFRESH TOKEN
    @Transactional
    public String rotateRefreshToken(String rawToken) {

        RefreshToken oldToken =
                validateRefreshToken(rawToken);

        User user = oldToken.getUser();

        String newRawToken =
                createRefreshToken(user);

        String newTokenHash =
                hashToken(newRawToken);

        oldToken.setRevokedAt(LocalDateTime.now());

        oldToken.setReplacedByTokenHash(newTokenHash);

        refreshTokenRepository.save(oldToken);

        return newRawToken;
    }

    // REVOKE SINGLE REFRESH TOKEN
    @Transactional
    public void revokeRefreshToken(String rawToken) {

        if (rawToken == null || rawToken.isBlank()
                || rawToken.length() > 512) {
            return;
        }

        String tokenHash = hashToken(rawToken);

        refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .ifPresent(token -> {

                    if (token.getRevokedAt() == null) {

                        token.setRevokedAt(LocalDateTime.now());

                        refreshTokenRepository.save(token);
                    }
                });
    }

    // REVOKE ALL USER SESSIONS
    @Transactional
    public void revokeAllUserTokens(Long userId) {

        refreshTokenRepository.revokeAllByUserId(
                userId,
                LocalDateTime.now()
        );
    }

    // GENERATE SHA-256 HASH
    private String hashToken(String rawToken) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    rawToken.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }
}