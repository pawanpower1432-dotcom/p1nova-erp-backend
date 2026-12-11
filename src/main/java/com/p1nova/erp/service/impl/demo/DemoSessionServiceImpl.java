package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.entity.DemoSession;
import com.p1nova.erp.repository.DemoSessionRepository;
import com.p1nova.erp.service.DemoSessionService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;

@Service
public class DemoSessionServiceImpl implements DemoSessionService {

    private static final int SESSION_DURATION_MINUTES = 60;
    private static final int ACCESS_DURATION_MINUTES = 10;

    private final DemoSessionRepository demoSessionRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public DemoSessionServiceImpl(
            DemoSessionRepository demoSessionRepository) {
        this.demoSessionRepository = demoSessionRepository;
    }

    @Override
    @Transactional
    public DemoTokens createSession() {

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime sessionExpiry =
                now.plusMinutes(SESSION_DURATION_MINUTES);

        String accessToken = generateToken();
        String refreshToken = generateToken();

        DemoSession session = new DemoSession();

        session.setFamilyId(UUID.randomUUID());
        session.setAccessTokenHash(hashToken(accessToken));
        session.setRefreshTokenHash(hashToken(refreshToken));
        session.setAccessExpiresAt(
                now.plusMinutes(ACCESS_DURATION_MINUTES));
        session.setRefreshExpiresAt(sessionExpiry);

        demoSessionRepository.save(session);

        return new DemoTokens(
                accessToken,
                refreshToken,
                session.getAccessExpiresAt(),
                sessionExpiry
        );
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isAccessTokenValid(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return false;
        }

        return demoSessionRepository
                .findByAccessTokenHashAndRevokedAtIsNullAndAccessExpiresAtAfter(
                        hashToken(rawToken),
                        LocalDateTime.now()
                )
                .isPresent();
    }

    @Override
    @Transactional(noRollbackFor = ResponseStatusException.class)
    public DemoTokens refreshSession(String rawRefreshToken) {

        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw unauthorized();
        }

        String refreshHash = hashToken(rawRefreshToken);

        DemoSession oldSession = demoSessionRepository
                .findByRefreshTokenHashForUpdate(refreshHash)
                .orElseThrow(this::unauthorized);

        LocalDateTime now = LocalDateTime.now();

        if (oldSession.getRevokedAt() != null) {

            demoSessionRepository.revokeAllByFamilyId(
                    oldSession.getFamilyId(), now);

            throw unauthorized();
        }

        if (!oldSession.getRefreshExpiresAt().isAfter(now)) {

            demoSessionRepository.revokeAllByFamilyId(
                    oldSession.getFamilyId(), now);

            throw unauthorized();
        }

        String newAccessToken = generateToken();
        String newRefreshToken = generateToken();

        oldSession.setRevokedAt(now);
        oldSession.setReplacedByRefreshTokenHash(
                hashToken(newRefreshToken));

        demoSessionRepository.save(oldSession);

        DemoSession newSession = new DemoSession();

        newSession.setFamilyId(oldSession.getFamilyId());
        newSession.setAccessTokenHash(hashToken(newAccessToken));
        newSession.setRefreshTokenHash(hashToken(newRefreshToken));

        LocalDateTime newAccessExpiry =
                now.plusMinutes(ACCESS_DURATION_MINUTES);

        LocalDateTime sessionExpiry =
                oldSession.getRefreshExpiresAt();

        if (newAccessExpiry.isAfter(sessionExpiry)) {
            newAccessExpiry = sessionExpiry;
        }

        newSession.setAccessExpiresAt(newAccessExpiry);
        newSession.setRefreshExpiresAt(sessionExpiry);

        demoSessionRepository.save(newSession);

        return new DemoTokens(
                newAccessToken,
                newRefreshToken,
                newAccessExpiry,
                sessionExpiry
        );
    }

    @Override
    @Transactional
    public void revokeSession(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            return;
        }

        String tokenHash = hashToken(rawToken);

        DemoSession session = demoSessionRepository
                .findByRefreshTokenHashForUpdate(tokenHash)
                .orElse(null);

        if (session == null) {
            return;
        }

        demoSessionRepository.revokeAllByFamilyId(
                session.getFamilyId(),
                LocalDateTime.now()
        );
    }

    private String generateToken() {

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private String hashToken(String token) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8));

            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm unavailable",
                    exception
            );
        }
    }

    private ResponseStatusException unauthorized() {

        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Demo session is invalid or expired"
        );
    }
}