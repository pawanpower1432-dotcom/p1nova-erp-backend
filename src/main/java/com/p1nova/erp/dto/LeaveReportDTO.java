package com.p1nova.erp.dto;

import com.p1nova.erp.enums.LeaveStatus;
import com.p1nova.erp.enums.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveReportDTO {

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