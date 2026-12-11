package com.p1nova.erp.controller;

import com.p1nova.erp.dto.AttendanceReportDTO;
import com.p1nova.erp.dto.EmployeeReportDTO;
import com.p1nova.erp.dto.LeaveReportDTO;
import com.p1nova.erp.dto.PayrollReportDTO;
import com.p1nova.erp.dto.ReportResponseDTO;
import com.p1nova.erp.service.ReportService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(
            ReportService reportService) {

        this.reportService = reportService;
    }


    @GetMapping
    public ReportResponseDTO getReport() {

        return reportService.getReport();
    }


    @GetMapping("/employees")
    public List<EmployeeReportDTO> getEmployeeReport() {

        return reportService.getEmployeeReport();
    }


    @GetMapping("/attendance")
    public List<AttendanceReportDTO> getAttendanceReport() {

        return reportService.getAttendanceReport();
    }


    @GetMapping("/leaves")
    public List<LeaveReportDTO> getLeaveReport() {

        return reportService.getLeaveReport();
    }


    @GetMapping("/payroll")
    public List<PayrollReportDTO> getPayrollReport() {

        return reportService.getPayrollReport();
    }
}