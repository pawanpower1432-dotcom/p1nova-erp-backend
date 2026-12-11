package com.p1nova.erp.dto.demo;

import java.time.LocalDate;

import com.p1nova.erp.enums.PayrollStatus;

import lombok.Data;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemoPayrollReportDTO {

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