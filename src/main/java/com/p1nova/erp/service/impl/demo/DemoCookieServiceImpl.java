package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.config.DemoCookieProperties;
import com.p1nova.erp.service.DemoCookieService;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class DemoCookieServiceImpl implements DemoCookieService {

    private final DemoCookieProperties properties;

    public DemoCookieServiceImpl(DemoCookieProperties properties) {
        this.properties = properties;
    }

    @Override
    public void setAccessCookie(
            HttpServletResponse response,
            String accessToken
    ) {
        ResponseCookie cookie = ResponseCookie
                .from(properties.getAccessName(), accessToken)
                .httpOnly(true)
                .secure(properties.isSecure())
                .sameSite(properties.getSameSite())
                .path("/api")
                .maxAge(Duration.ofSeconds(
                        properties.getAccessMaxAge()
                ))
                .build();

        response.addHeader("Set-Cookie", cookie.toString());
    }

    @Override
    public void setRefreshCookie(
            HttpServletResponse response,
            String refreshToken
    ) {
        ResponseCookie cookie = ResponseCookie
                .from(properties.getRefreshName(), refreshToken)
                .httpOnly(true)
                .secure(properties.isSecure())
                .sameSite(properties.getSameSite())
                .path("/api/auth/demo")
                .maxAge(Duration.ofSeconds(
                        properties.getRefreshMaxAge()
                ))
                .build();

        response.addHeader("Set-Cookie", cookie.toString());
    }

    @Override
    public void clearCookies(HttpServletResponse response) {

        ResponseCookie accessCookie = ResponseCookie
                .from(properties.getAccessName(), "")
                .httpOnly(true)
                .secure(properties.isSecure())
                .sameSite(properties.getSameSite())
                .path("/api")
                .maxAge(Duration.ZERO)
                .build();

        ResponseCookie refreshCookie = ResponseCookie
                .from(properties.getRefreshName(), "")
                .httpOnly(true)
                .secure(properties.isSecure())
                .sameSite(properties.getSameSite())
                .path("/api/auth/demo")
                .maxAge(Duration.ZERO)
                .build();

        response.addHeader("Set-Cookie", accessCookie.toString());
        response.addHeader("Set-Cookie", refreshCookie.toString());
    }
}