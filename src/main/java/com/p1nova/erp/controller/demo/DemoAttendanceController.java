package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoAttendanceDTO;
import com.p1nova.erp.service.demo.DemoAttendanceService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/attendance")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoAttendanceController {

    private final DemoAttendanceService demoAttendanceService;

    public DemoAttendanceController(
            DemoAttendanceService demoAttendanceService) {
        this.demoAttendanceService = demoAttendanceService;
    }

    @GetMapping
    public List<DemoAttendanceDTO> getAllAttendance() {
        return demoAttendanceService.getAllAttendance();
    }

    @GetMapping("/{id}")
    public DemoAttendanceDTO getAttendanceById(
            @PathVariable Long id) {

        return demoAttendanceService.getAttendanceById(id);
    }

    @GetMapping("/employee/{employeeId}")
    public List<DemoAttendanceDTO> getEmployeeAttendance(
            @PathVariable Long employeeId) {

        return demoAttendanceService.getEmployeeAttendance(employeeId);
    }
}