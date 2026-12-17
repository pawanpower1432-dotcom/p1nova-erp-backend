package com.p1nova.erp.security;

import com.p1nova.erp.config.DemoCookieProperties;
import com.p1nova.erp.entity.User;
import com.p1nova.erp.enums.Role;
import com.p1nova.erp.repository.UserRepository;
import com.p1nova.erp.service.DemoSessionService;
import com.p1nova.erp.enums.EmployeeStatus;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String DEMO_PRINCIPAL = "P1NOVA_RECRUITER_DEMO";

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final UserRepository userRepository;
    private final DemoCookieProperties cookieProperties;
    private final DemoSessionService demoSessionService;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserDetailsService userDetailsService,
            UserRepository userRepository,
            DemoCookieProperties cookieProperties,
            DemoSessionService demoSessionService) {

        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.userRepository = userRepository;
        this.cookieProperties = cookieProperties;
        this.demoSessionService = demoSessionService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/auth/demo/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        String demoAccessToken = getCookieValue(
                request,
                cookieProperties.getAccessName()
        );

        // Reject ambiguous authentication sources.
        if (demoAccessToken != null && authHeader != null) {
            sendUnauthorized(response);
            return;
        }

        // DEMO COOKIE AUTHENTICATION
        if (demoAccessToken != null) {

            if (demoAccessToken.isBlank()
                    || !demoSessionService.isAccessTokenValid(demoAccessToken)) {

                sendUnauthorized(response);
                return;
            }

            if (SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                DEMO_PRINCIPAL,
                                null,
                                List.of(
                                        new SimpleGrantedAuthority(
                                                "ROLE_DEMO_VIEWER"
                                        )
                                )
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            }

            filterChain.doFilter(request, response);
            return;
        }

        // NORMAL USER JWT AUTHENTICATION
        if (authHeader == null) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!authHeader.startsWith("Bearer ")) {
            sendUnauthorized(response);
            return;
        }

        String token = authHeader.substring(7).trim();

        if (token.isBlank()) {
            sendUnauthorized(response);
            return;
        }

        try {

            if (!jwtService.isAccessToken(token)) {
                sendUnauthorized(response);
                return;
            }

            String username = jwtService.extractUsername(token);

            if (username == null || username.isBlank()) {
                sendUnauthorized(response);
                return;
            }

            if (SecurityContextHolder.getContext()
                    .getAuthentication() == null) {

                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(username);

                if (!jwtService.isTokenValid(
                        token, userDetails.getUsername())) {

                    sendUnauthorized(response);
                    return;
                }

                User user = userRepository.findByUsername(username)
                        .orElse(null);

                if (user == null) {
                    sendUnauthorized(response);
                    return;
                }

                if (!userDetails.isEnabled()
                        || !userDetails.isAccountNonLocked()) {

                    sendUnauthorized(response);
                    return;
                }

                if (user.getEmployee() == null
                        || user.getEmployee().getStatus() != EmployeeStatus.ACTIVE) {

                    sendUnauthorized(response);
                    return;
                }

                Integer tokenVersion =
                        jwtService.extractTokenVersion(token);

                if (tokenVersion == null
                        || !tokenVersion.equals(user.getTokenVersion())) {

                    sendUnauthorized(response);
                    return;
                }

                // Demo role cannot authenticate through normal JWT.
                if (user.getRole() == Role.DEMO_VIEWER) {
                    sendUnauthorized(response);
                    return;
                }

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                SecurityContextHolder.getContext()
                        .setAuthentication(authentication);
            }

            filterChain.doFilter(request, response);

        } catch (JwtException
                 | IllegalArgumentException
                 | AuthenticationException exception) {

            SecurityContextHolder.clearContext();
            sendUnauthorized(response);
        }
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

    private void sendUnauthorized(
            HttpServletResponse response)
            throws IOException {

        SecurityContextHolder.clearContext();

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(
                "{\"status\":401,\"error\":\"Unauthorized\","
                        + "\"message\":\"Invalid or expired access token\"}"
        );
    }
}