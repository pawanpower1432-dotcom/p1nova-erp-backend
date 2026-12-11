package com.p1nova.erp.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProfileUpdateRequestDTO {

    private String name;
    private String email;
    private String phone;
}