package com.p1nova.erp.dto.demo;

import java.time.LocalDate;

public record DemoWeeklyOffDTO(
        Long id,
        Long employeeId,
        String employeeCode,
        String employeeName,
        String departmentName,
        LocalDate weekStartDate,
        LocalDate weekEndDate,
        LocalDate weeklyOffDate,
        String weeklyOffDay,
        String status
) {
}