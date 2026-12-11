package com.p1nova.erp.dto;

import com.p1nova.erp.enums.EmployeeStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeReportDTO {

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