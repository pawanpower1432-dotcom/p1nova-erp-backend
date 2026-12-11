package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoLeaveDTO;
import com.p1nova.erp.service.demo.DemoLeaveService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/leaves")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoLeaveController {

    private final DemoLeaveService demoLeaveService;

    public DemoLeaveController(DemoLeaveService demoLeaveService) {
        this.demoLeaveService = demoLeaveService;
    }

    @GetMapping
    public List<DemoLeaveDTO> getAllDemoLeaves() {
        return demoLeaveService.getAllDemoLeaves();
    }

    @GetMapping("/{id}")
    public DemoLeaveDTO getDemoLeaveById(@PathVariable Long id) {
        return demoLeaveService.getDemoLeaveById(id);
    }

    @GetMapping("/employee/{employeeId}")
    public List<DemoLeaveDTO> getEmployeeDemoLeaves(
            @PathVariable Long employeeId) {
        return demoLeaveService.getEmployeeDemoLeaves(employeeId);
    }
}