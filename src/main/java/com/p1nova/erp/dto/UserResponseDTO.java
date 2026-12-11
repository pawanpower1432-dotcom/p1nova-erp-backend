package com.p1nova.erp.dto;

import com.p1nova.erp.enums.EmployeeStatus;
import com.p1nova.erp.enums.Role;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class UserResponseDTO {

    private Long id;

    private String username;

    private String employeeName;

    private String email;

    private String department;

    private Role role;

    private EmployeeStatus status;

    private LocalDateTime lastLogin;

    public UserResponseDTO() {
    }

    public UserResponseDTO(
            Long id,
            String username,
            String employeeName,
            String email,
            String department,
            Role role,
            EmployeeStatus status,
            LocalDateTime lastLogin) {

        this.id = id;
        this.username = username;
        this.employeeName = employeeName;
        this.email = email;
        this.department = department;
        this.role = role;
        this.status = status;
        this.lastLogin = lastLogin;
    }
}