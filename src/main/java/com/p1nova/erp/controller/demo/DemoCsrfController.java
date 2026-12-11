package com.p1nova.erp.controller.demo;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth/demo")
public class DemoCsrfController {

    @GetMapping("/csrf")
    public Map<String, String> getCsrfToken(
            HttpServletRequest request,
            HttpServletResponse response) {

        CsrfToken csrfToken = (CsrfToken) request.getAttribute(
                CsrfToken.class.getName()
        );

        if (csrfToken == null) {
            throw new IllegalStateException(
                    "CSRF token is not available"
            );
        }

        // Force token generation and cookie creation.
        String token = csrfToken.getToken();

        response.setHeader("Cache-Control", "no-store");

        return Map.of(
                "headerName", csrfToken.getHeaderName(),
                "parameterName", csrfToken.getParameterName(),
                "token", token
        );
    }
}