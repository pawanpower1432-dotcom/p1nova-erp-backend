package com.p1nova.erp.dto.demo;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.p1nova.erp.enums.AttendanceStatus;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemoAttendanceReportDTO {

    private Long id;

    private Long employeeId;

    private String employeeName;

    private LocalDate attendanceDate;

    private LocalDateTime checkIn;

    private LocalDateTime checkOut;

    private Double workingHours;

    private AttendanceStatus status;
}