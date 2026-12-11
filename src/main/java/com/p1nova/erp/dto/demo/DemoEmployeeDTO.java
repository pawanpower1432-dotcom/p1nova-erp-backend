package com.p1nova.erp.dto.demo;

import java.time.LocalDate;

public record DemoEmployeeDTO(

        Long id,

        String employeeCode,

        String name,

        String email,

        String departmentName,

        String designation,

        String status,

        LocalDate joiningDate

) {
}