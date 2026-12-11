package com.p1nova.erp.service;

import java.time.LocalDateTime;

public interface DemoSessionService {

    record DemoTokens(
            String accessToken,
            String refreshToken,
            LocalDateTime accessExpiresAt,
            LocalDateTime sessionExpiresAt
    ) {}

    DemoTokens createSession();

    boolean isAccessTokenValid(String rawToken);

    DemoTokens refreshSession(String rawRefreshToken);

    void revokeSession(String rawToken);
}