package com.p1nova.erp.controller.demo;

import com.p1nova.erp.config.DemoCookieProperties;
import com.p1nova.erp.service.DemoCookieService;
import com.p1nova.erp.service.DemoSessionService;
import com.p1nova.erp.service.DemoSessionService.DemoTokens;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth/demo")
public class DemoAuthController {

    private final DemoSessionService demoSessionService;
    private final DemoCookieService demoCookieService;
    private final DemoCookieProperties cookieProperties;

    public DemoAuthController(
            DemoSessionService demoSessionService,
            DemoCookieService demoCookieService,
            DemoCookieProperties cookieProperties) {

        this.demoSessionService = demoSessionService;
        this.demoCookieService = demoCookieService;
        this.cookieProperties = cookieProperties;
    }

    // One-click recruiter demo login
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestHeader("X-XSRF-TOKEN") String csrfToken,
            HttpServletResponse response) {

        DemoTokens tokens = demoSessionService.createSession();

        setSessionCookies(response, tokens);

        response.setHeader("Cache-Control", "no-store");

        return ResponseEntity.ok(
                Map.of(
                        "success", true,
                        "message", "Demo session started successfully",
                        "accessExpiresAt", tokens.accessExpiresAt(),
                        "sessionExpiresAt", tokens.sessionExpiresAt()
                )
        );
    }

    // Refresh demo access token
    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refresh(
            @RequestHeader("X-XSRF-TOKEN") String csrfToken,
            HttpServletRequest request,
            HttpServletResponse response) {

        String refreshToken = getCookieValue(
                request,
                cookieProperties.getRefreshName()
        );

        if (refreshToken == null || refreshToken.isBlank()) {
            throw unauthorized();
        }

        DemoTokens tokens =
                demoSessionService.refreshSession(refreshToken);

        setSessionCookies(response, tokens);

        response.setHeader("Cache-Control", "no-store");

        return ResponseEntity.ok(
                Map.of(
                        "success", true,
                        "message", "Demo session refreshed",
                        "accessExpiresAt", tokens.accessExpiresAt(),
                        "sessionExpiresAt", tokens.sessionExpiresAt()
                )
        );
    }

    // Revoke demo session
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(
            @RequestHeader("X-XSRF-TOKEN") String csrfToken,
            HttpServletRequest request,
            HttpServletResponse response) {

        String refreshToken = getCookieValue(
                request,
                cookieProperties.getRefreshName()
        );

        if (refreshToken != null && !refreshToken.isBlank()) {
            demoSessionService.revokeSession(refreshToken);
        }

        demoCookieService.clearCookies(response);

        response.setHeader("Cache-Control", "no-store");

        return ResponseEntity.ok(
                Map.of(
                        "success", true,
                        "message", "Demo session ended"
                )
        );
    }

    private void setSessionCookies(
            HttpServletResponse response,
            DemoTokens tokens) {

        demoCookieService.setAccessCookie(
                response,
                tokens.accessToken()
        );

        demoCookieService.setRefreshCookie(
                response,
                tokens.refreshToken()
        );
    }

    private String getCookieValue(
            HttpServletRequest request,
            String cookieName) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }

    private ResponseStatusException unauthorized() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Demo session is invalid or expired"
        );
    }
}