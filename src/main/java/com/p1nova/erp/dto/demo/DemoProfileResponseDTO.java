package com.p1nova.erp.dto.demo;

import com.p1nova.erp.enums.EmployeeStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemoProfileResponseDTO {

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