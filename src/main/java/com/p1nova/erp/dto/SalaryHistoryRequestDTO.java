package com.p1nova.erp.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class SalaryHistoryRequestDTO {

    @NotNull
    private Long employeeId;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private Double monthlySalary;

    @NotNull
    private LocalDate effectiveFrom;

    public SalaryHistoryRequestDTO() {
    }

}