package com.p1nova.erp.dto;

import com.p1nova.erp.enums.PayrollStatus;
import lombok.Getter;
import java.time.LocalDate;

@Getter
public class PayrollResponseDTO {

    private final Long id;
    private final Long employeeId;
    private final String employeeName;
    private final LocalDate payrollMonth;
    private final Double monthlySalary;
    private final Integer workingDays;
    private final Integer paidDays;
    private final Integer unpaidDays;
    private final Double perDaySalary;
    private final Double deductions;
    private final Double netSalary;
    private final PayrollStatus status;

    public PayrollResponseDTO(
            Long id,
            Long employeeId,
            String employeeName,
            LocalDate payrollMonth,
            Double monthlySalary,
            Integer workingDays,
            Integer paidDays,
            Integer unpaidDays,
            Double perDaySalary,
            Double deductions,
            Double netSalary,
            PayrollStatus status) {

        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.payrollMonth = payrollMonth;
        this.monthlySalary = monthlySalary;
        this.workingDays = workingDays;
        this.paidDays = paidDays;
        this.unpaidDays = unpaidDays;
        this.perDaySalary = perDaySalary;
        this.deductions = deductions;
        this.netSalary = netSalary;
        this.status = status;
    }

}