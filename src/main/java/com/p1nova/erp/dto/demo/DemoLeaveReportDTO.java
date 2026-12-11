package com.p1nova.erp.dto.demo;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.p1nova.erp.enums.LeaveType;
import com.p1nova.erp.enums.LeaveStatus;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemoLeaveReportDTO {

    private Long id;

    private Long employeeId;

    private String employeeName;

    private LeaveType leaveType;

    private LocalDate startDate;

    private LocalDate endDate;

    private String reason;

    private LeaveStatus status;

    private LocalDateTime appliedAt;
}