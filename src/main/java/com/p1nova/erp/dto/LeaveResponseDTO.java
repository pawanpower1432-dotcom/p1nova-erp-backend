package com.p1nova.erp.dto;

import com.p1nova.erp.enums.LeaveStatus;
import com.p1nova.erp.enums.LeaveType;
import lombok.Getter;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
public class LeaveResponseDTO {

    private final Long id;
    private final Long employeeId;
    private final String employeeName;
    private final LeaveType leaveType;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final String reason;
    private final LeaveStatus status;
    private final LocalDateTime appliedAt;

    public LeaveResponseDTO(
            Long id,
            Long employeeId,
            String employeeName,
            LeaveType leaveType,
            LocalDate startDate,
            LocalDate endDate,
            String reason,
            LeaveStatus status,
            LocalDateTime appliedAt) {

        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.leaveType = leaveType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.status = status;
        this.appliedAt = appliedAt;
    }

}