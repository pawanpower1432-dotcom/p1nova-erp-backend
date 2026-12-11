package com.p1nova.erp.controller;

import com.p1nova.erp.dto.SalaryHistoryRequestDTO;
import com.p1nova.erp.dto.SalaryHistoryResponseDTO;
import com.p1nova.erp.service.SalaryHistoryService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/salary")
@SecurityRequirement(name = "BearerAuth")
public class SalaryHistoryController {

    @Autowired
    private SalaryHistoryService salaryHistoryService;

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @PostMapping
    public SalaryHistoryResponseDTO createSalary(
            @Valid @RequestBody SalaryHistoryRequestDTO request) {

        return salaryHistoryService.createSalary(request);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @GetMapping
    public List<SalaryHistoryResponseDTO>
    getAllSalaryHistory() {

        return salaryHistoryService.getAllSalaryHistory();
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/employee/{employeeId}")
    public List<SalaryHistoryResponseDTO>
    getEmployeeSalaryHistory(
            @PathVariable Long employeeId) {

        return salaryHistoryService
                .getEmployeeSalaryHistory(employeeId);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/employee/{employeeId}/current")
    public SalaryHistoryResponseDTO getCurrentSalary(
            @PathVariable Long employeeId) {

        return salaryHistoryService
                .getCurrentSalary(employeeId);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @PutMapping("/{id}")
    public SalaryHistoryResponseDTO updateSalary(
            @PathVariable Long id,
            @Valid @RequestBody SalaryHistoryRequestDTO request) {

        return salaryHistoryService
                .updateSalary(id, request);
    }
}