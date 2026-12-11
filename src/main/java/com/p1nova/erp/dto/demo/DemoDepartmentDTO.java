package com.p1nova.erp.dto.demo;

public record DemoDepartmentDTO(
        Long id,
        String departmentCode,
        String departmentName,
        String description,
        Integer employeeCount,
        String status
) {}