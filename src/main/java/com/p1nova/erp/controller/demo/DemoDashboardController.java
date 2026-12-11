package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoDashboardDTO;
import com.p1nova.erp.service.demo.DemoDashboardService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/demo/dashboard")
public class DemoDashboardController {

    private final DemoDashboardService demoDashboardService;

    public DemoDashboardController(
            DemoDashboardService demoDashboardService) {

        this.demoDashboardService = demoDashboardService;
    }

    @GetMapping
    @PreAuthorize("hasRole('DEMO_VIEWER')")
    public DemoDashboardDTO getDashboard() {

        return demoDashboardService.getDashboard();
    }
}