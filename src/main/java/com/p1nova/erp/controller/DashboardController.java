package com.p1nova.erp.controller;

import com.p1nova.erp.dto.DashboardResponseDTO;
import com.p1nova.erp.service.DashboardService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@SecurityRequirement(name = "BearerAuth")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    public DashboardResponseDTO getDashboard() {

        return dashboardService.getDashboard();
    }
}