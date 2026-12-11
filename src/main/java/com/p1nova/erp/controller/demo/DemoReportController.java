package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoReportResponseDTO;
import com.p1nova.erp.dto.demo.DemoEmployeeReportDTO;
import com.p1nova.erp.dto.demo.DemoAttendanceReportDTO;
import com.p1nova.erp.dto.demo.DemoLeaveReportDTO;
import com.p1nova.erp.dto.demo.DemoPayrollReportDTO;

import com.p1nova.erp.service.demo.DemoReportService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/demo/reports")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoReportController {

    private final DemoReportService demoReportService;

    public DemoReportController(
            DemoReportService demoReportService) {
        this.demoReportService = demoReportService;
    }

    @GetMapping
    public DemoReportResponseDTO getDemoReport() {
        return demoReportService.getDemoReport();
    }

    @GetMapping("/employees")
    public List<DemoEmployeeReportDTO> getDemoEmployeeReport() {
        return demoReportService.getDemoEmployeeReport();
    }

    @GetMapping("/attendance")
    public List<DemoAttendanceReportDTO> getDemoAttendanceReport() {
        return demoReportService.getDemoAttendanceReport();
    }

    @GetMapping("/leaves")
    public List<DemoLeaveReportDTO> getDemoLeaveReport() {
        return demoReportService.getDemoLeaveReport();
    }

    @GetMapping("/payroll")
    public List<DemoPayrollReportDTO> getDemoPayrollReport() {
        return demoReportService.getDemoPayrollReport();
    }
}