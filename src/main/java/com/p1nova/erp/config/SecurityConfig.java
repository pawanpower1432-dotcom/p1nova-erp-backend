package com.p1nova.erp.config;

import com.p1nova.erp.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.util.matcher.RequestMatcher;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // CSRF protection for all unsafe demo endpoints.
    private RequestMatcher demoRequestMatcher() {

        return request -> {

            String method = request.getMethod();

            boolean unsafeMethod =
                    !method.equals("GET")
                            && !method.equals("HEAD")
                            && !method.equals("TRACE")
                            && !method.equals("OPTIONS");

            if (!unsafeMethod) {
                return false;
            }

            String path = request.getRequestURI();

            return path.startsWith("/api/auth/demo/")
                    || path.startsWith("/api/demo/");
        };
    }

    // Demo users must not access normal authenticated APIs.
    private AuthorizationDecision nonDemoAuthenticated(
            Authentication authentication) {

        boolean authenticated =
                authentication != null
                        && authentication.isAuthenticated();

        boolean demoUser =
                authenticated
                        && authentication.getAuthorities().stream()
                        .anyMatch(authority ->
                                authority.getAuthority()
                                        .equals("ROLE_DEMO_VIEWER"));

        return new AuthorizationDecision(
                authenticated && !demoUser
        );
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf
                        .csrfTokenRepository(
                                CookieCsrfTokenRepository.withHttpOnlyFalse()
                        )
                        .csrfTokenRequestHandler(
                                new CsrfTokenRequestAttributeHandler()
                        )
                        .requireCsrfProtectionMatcher(
                                demoRequestMatcher()
                        )
                )

                .cors(Customizer.withDefaults())

                .authorizeHttpRequests(auth -> auth

                        // Demo CSRF token endpoint.
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/demo/csrf"
                        ).permitAll()

                        // Public one-click demo login.
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/demo/login"
                        ).permitAll()

                        // These endpoints validate their own refresh/session cookies.
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/demo/refresh",
                                "/api/auth/demo/logout"
                        ).permitAll()

                        // Demo users can access only demo GET APIs.
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/demo/**"
                        ).hasRole("DEMO_VIEWER")

                        // Block all other demo API methods.
                        .requestMatchers(
                                "/api/demo/**"
                        ).denyAll()

                        // Existing public authentication endpoints.
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/refresh",
                                "/api/auth/forgot-password",
                                "/api/auth/reset-password"
                        ).permitAll()

                        .requestMatchers("/uploads/**").permitAll()

                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Other authenticated APIs reject DEMO_VIEWER.
                        .requestMatchers("/api/**")
                        .access((authentication, context) ->
                                nonDemoAuthenticated(
                                        authentication.get()
                                )
                        )

                        .anyRequest()
                        .authenticated()
                )

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                authenticationEntryPoint()
                        )

                        .accessDeniedHandler(
                                accessDeniedHandler()
                        )
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {

        return (request, response, authException) -> {

            response.setStatus(401);
            response.setContentType("application/json");

            response.getWriter().write(
                    "{\"status\":401,\"error\":\"Unauthorized\","
                            + "\"message\":\"Authentication required\"}"
            );
        };
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {

        return (request, response, accessDeniedException) -> {

            response.setStatus(403);
            response.setContentType("application/json");

            response.getWriter().write(
                    "{\"status\":403,\"error\":\"Forbidden\","
                            + "\"message\":\"Access denied\"}"
            );
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOriginPatterns(
                List.of(
                        "http://localhost:5173",
                        "http://127.0.0.1:5173",
                        "http://192.168.1.11:5173",
                        "http://10.141.189.193:5173",
                        "https://*.trycloudflare.com",
                        "https://p1nova-erp-frontend.pages.dev"
                )
        );

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(List.of("*"));

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}