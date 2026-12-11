package com.p1nova.erp.dto.demo;

import com.p1nova.erp.enums.EmployeeStatus;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemoEmployeeReportDTO {

    private Long id;

    private String name;

    private String email;

    private String phone;

    private Long departmentId;

    private String departmentName;

    private String designation;

    private Double salary;

    private EmployeeStatus status;
}