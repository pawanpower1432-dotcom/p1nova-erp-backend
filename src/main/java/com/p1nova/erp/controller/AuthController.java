package com.p1nova.erp.controller;

import com.p1nova.erp.dto.*;
import com.p1nova.erp.service.AuthService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(
            @Valid @RequestBody LoginRequestDTO request) {

        return ResponseEntity.ok(authService.login(request));
    }

    // REFRESH TOKEN
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refreshToken(
            @Valid @RequestBody RefreshTokenRequestDTO request) {

        return ResponseEntity.ok(authService.refreshToken(request));
    }

    // LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @Valid @RequestBody RefreshTokenRequestDTO request) {

        authService.logout(request);

        return ResponseEntity.ok("Logged out successfully");
    }

    // UPDATE ROLE
    @PatchMapping("/role")
    @PreAuthorize("hasRole('CEO')")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<String> updateRole(
            @Valid @RequestBody UpdateRoleRequestDTO request) {

        authService.updateRole(request);

        return ResponseEntity.ok("Role updated successfully");
    }

    // FORGOT PASSWORD
    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequestDTO request) {

        return ResponseEntity.ok(
                authService.forgotPassword(request));
    }

    // RESET PASSWORD
    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(
            @Valid @RequestBody ResetPasswordRequestDTO request) {

        return ResponseEntity.ok(
                authService.resetPassword(request));
    }

    // CREATE USER ACCOUNT
    @PostMapping("/create-account")
    @PreAuthorize("hasRole('HR')")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<String> createUserAccount(
            @Valid @RequestBody CreateUserRequestDTO request) {

        authService.createUserAccount(request);

        return ResponseEntity.ok(
                "User account created successfully");
    }

    // CHANGE CREDENTIALS
    @PatchMapping("/change-credentials")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<String> changeCredentials(
            @Valid @RequestBody ChangeCredentialsRequestDTO request) {

        authService.changeCredentials(request);

        return ResponseEntity.ok(
                "Credentials updated successfully");
    }

    // GET ALL USERS
    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @SecurityRequirement(name = "BearerAuth")
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {

        return ResponseEntity.ok(authService.getAllUsers());
    }
}