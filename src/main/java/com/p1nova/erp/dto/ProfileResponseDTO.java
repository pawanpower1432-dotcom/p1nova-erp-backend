package com.p1nova.erp.dto;

import com.p1nova.erp.enums.EmployeeStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProfileResponseDTO {

    private Long id;
    private String username;
    private String role;

    private String name;
    private String email;
    private String phone;

    private Long departmentId;
    private String departmentName;

    private String designation;
    private Double salary;
    private EmployeeStatus status;
    private String profilePhotoUrl;
}