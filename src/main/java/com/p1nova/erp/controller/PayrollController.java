package com.p1nova.erp.controller;

import com.p1nova.erp.dto.PayrollRequestDTO;
import com.p1nova.erp.dto.PayrollResponseDTO;
import com.p1nova.erp.service.PayrollService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
@SecurityRequirement(name = "BearerAuth")
public class PayrollController {

    @Autowired
    private PayrollService payrollService;

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @PostMapping("/generate")
    public PayrollResponseDTO generatePayroll(
            @Valid @RequestBody PayrollRequestDTO request) {

        return payrollService.generatePayroll(request);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @GetMapping
    public List<PayrollResponseDTO> getAllPayroll() {

        return payrollService.getAllPayroll();
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @GetMapping("/{id}")
    public PayrollResponseDTO getPayrollById(
            @PathVariable Long id) {

        return payrollService.getPayrollById(id);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/employee/{employeeId}")
    public List<PayrollResponseDTO> getEmployeePayroll(
            @PathVariable Long employeeId) {

        return payrollService.getEmployeePayroll(employeeId);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @PutMapping("/{id}/pay")
    public PayrollResponseDTO markAsPaid(
            @PathVariable Long id) {

        return payrollService.markAsPaid(id);
    }
}