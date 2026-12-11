package com.p1nova.erp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class PayrollRequestDTO {

    @NotNull(message = "Employee ID is required")
    private Long employeeId;

    @NotNull(message = "Payroll month is required")
    private LocalDate payrollMonth;

    @Min(value = 0, message = "Unpaid days cannot be negative")
    private Integer unpaidDays = 0;

    public PayrollRequestDTO() {
    }
}