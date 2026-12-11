package com.p1nova.erp.dto.demo;

import java.time.LocalDateTime;

public record DemoAuthUserDTO(
        Long id,
        String username,
        String employeeName,
        String email,
        String department,
        String role,
        String status,
        LocalDateTime lastLogin
) {
}