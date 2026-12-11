package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoPayrollDTO;
import com.p1nova.erp.service.demo.DemoPayrollService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/payroll")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoPayrollController {

    private final DemoPayrollService demoPayrollService;

    public DemoPayrollController(DemoPayrollService demoPayrollService) {
        this.demoPayrollService = demoPayrollService;
    }

    // Get all demo payroll records
    @GetMapping
    public List<DemoPayrollDTO> getAllDemoPayroll() {
        return demoPayrollService.getAllDemoPayroll();
    }

    // Get payroll record by ID
    @GetMapping("/{id}")
    public DemoPayrollDTO getDemoPayrollById(@PathVariable Long id) {
        return demoPayrollService.getDemoPayrollById(id);
    }

    // Get employee payroll history
    @GetMapping("/employee/{employeeId}")
    public List<DemoPayrollDTO> getEmployeeDemoPayroll(
            @PathVariable Long employeeId) {
        return demoPayrollService.getEmployeeDemoPayroll(employeeId);
    }
}