package com.p1nova.erp.service;

import jakarta.servlet.http.HttpServletResponse;

public interface DemoCookieService {

    void setAccessCookie(
            HttpServletResponse response,
            String accessToken
    );

    void setRefreshCookie(
            HttpServletResponse response,
            String refreshToken
    );

    void clearCookies(HttpServletResponse response);
}