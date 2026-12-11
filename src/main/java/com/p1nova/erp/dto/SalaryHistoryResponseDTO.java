package com.p1nova.erp.dto;

import java.time.LocalDate;
import lombok.Getter;

@Getter
public class SalaryHistoryResponseDTO {

    private final Long id;
    private final Long employeeId;
    private final String employeeName;
    private final Double monthlySalary;
    private final LocalDate effectiveFrom;
    private final LocalDate effectiveTo;

    public SalaryHistoryResponseDTO(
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

}