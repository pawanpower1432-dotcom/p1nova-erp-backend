package com.p1nova.erp.dto.demo;

import com.p1nova.erp.enums.LeaveStatus;
import com.p1nova.erp.enums.LeaveType;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record DemoLeaveDTO(

        Long id,

        Long employeeId,

        String employeeName,

        LeaveType leaveType,

        LocalDate startDate,

        LocalDate endDate,

        String reason,

        LeaveStatus status,

        LocalDateTime appliedAt

) {}