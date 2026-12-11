package com.p1nova.erp.dto.demo;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DemoPayrollDTO(

        Long id,

        Long employeeId,

        String employeeCode,

        String employeeName,

        String departmentName,

        String designation,

        String salaryMonth,

        BigDecimal basicSalary,

        BigDecimal allowances,

        BigDecimal deductions,

        BigDecimal netSalary,

        LocalDate paymentDate,

        String paymentStatus

) {}