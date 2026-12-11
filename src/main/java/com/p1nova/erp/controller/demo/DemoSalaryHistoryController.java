package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoSalaryHistoryDTO;
import com.p1nova.erp.service.demo.DemoSalaryHistoryService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/salary-history")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoSalaryHistoryController {

    @Autowired
    private DemoSalaryHistoryService demoSalaryHistoryService;

    @GetMapping
    public List<DemoSalaryHistoryDTO> getAllDemoSalaryHistory() {
        return demoSalaryHistoryService.getAllDemoSalaryHistory();
    }

    @GetMapping("/{id}")
    public DemoSalaryHistoryDTO getDemoSalaryHistoryById(
            @PathVariable Long id) {
        return demoSalaryHistoryService.getDemoSalaryHistoryById(id);
    }

    @GetMapping("/employee/{employeeId}")
    public List<DemoSalaryHistoryDTO> getDemoSalaryHistoryByEmployeeId(
            @PathVariable Long employeeId) {
        return demoSalaryHistoryService
                .getDemoSalaryHistoryByEmployeeId(employeeId);
    }

    @GetMapping("/employee/{employeeId}/current")
    public DemoSalaryHistoryDTO getCurrentDemoSalaryByEmployeeId(
            @PathVariable Long employeeId) {
        return demoSalaryHistoryService
                .getCurrentDemoSalaryByEmployeeId(employeeId);
    }
}