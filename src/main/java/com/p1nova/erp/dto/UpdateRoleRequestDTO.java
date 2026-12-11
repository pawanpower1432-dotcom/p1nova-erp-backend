package com.p1nova.erp.dto;

import com.p1nova.erp.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@SuppressWarnings("unused")
public class UpdateRoleRequestDTO {

    @NotBlank(message = "Username is required")
    private String username;

    @NotNull(message = "Role is required")
    private Role role;

    public UpdateRoleRequestDTO() {
    }

    public UpdateRoleRequestDTO(
            String username,
            Role role) {

        this.username = username;
        this.role = role;
    }
}