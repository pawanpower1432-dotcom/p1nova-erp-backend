package com.p1nova.erp.dto;

import com.p1nova.erp.enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDTO {

    private String username;
    private String password;
    private Role role;

    public RegisterRequestDTO() {}

}