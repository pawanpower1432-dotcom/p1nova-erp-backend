package com.p1nova.erp.dto.demo;

import java.time.LocalDate;
import java.time.LocalTime;

public record DemoAttendanceDTO(

        Long id,

        Long employeeId,

        String employeeCode,

        String employeeName,

        String departmentName,

        LocalDate attendanceDate,

        LocalTime checkInTime,

        LocalTime checkOutTime,

        String status,

        String workingHours

) {}