package com.p1nova.erp.dto;

import com.p1nova.erp.enums.PayrollStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayrollReportDTO {

    private Long id;

    private Long employeeId;
    private String employeeName;

    private LocalDate payrollMonth;

    private Double monthlySalary;

    private Integer workingDays;
    private Integer paidDays;
    private Integer unpaidDays;

    private Double perDaySalary;
    private Double deductions;
    private Double netSalary;

    private PayrollStatus status;
}