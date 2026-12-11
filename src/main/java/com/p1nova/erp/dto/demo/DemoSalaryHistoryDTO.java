package com.p1nova.erp.dto.demo;

import java.time.LocalDate;

public class DemoSalaryHistoryDTO {

    private final Long id;
    private final Long employeeId;
    private final String employeeName;
    private final Double monthlySalary;
    private final LocalDate effectiveFrom;
    private final LocalDate effectiveTo;

    public DemoSalaryHistoryDTO(
            Long id,
            Long employeeId,
            String employeeName,
            Double monthlySalary,
            LocalDate effectiveFrom,
            LocalDate effectiveTo) {

        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.monthlySalary = monthlySalary;
        this.effectiveFrom = effectiveFrom;
        this.effectiveTo = effectiveTo;
    }

    public Long getId() {
        return id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public Double getMonthlySalary() {
        return monthlySalary;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }
}