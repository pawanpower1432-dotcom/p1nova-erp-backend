package com.p1nova.erp.controller;

import com.p1nova.erp.dto.AttendanceRequestDTO;
import com.p1nova.erp.dto.AttendanceResponseDTO;
import com.p1nova.erp.service.AttendanceService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    @Autowired
    private AttendanceService attendanceService;

    @PreAuthorize("hasAnyRole('MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @PostMapping("/check-in")
    public AttendanceResponseDTO checkIn(
            @Valid @RequestBody AttendanceRequestDTO request) {

        return attendanceService.checkIn(request);
    }

    @PreAuthorize("hasAnyRole('MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @PutMapping("/check-out/{employeeId}")
    public AttendanceResponseDTO checkOut(
            @PathVariable Long employeeId) {

        return attendanceService.checkOut(employeeId);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD')")
    @GetMapping
    public List<AttendanceResponseDTO> getAllAttendance() {

        return attendanceService.getAllAttendance();
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/{id}")
    public AttendanceResponseDTO getAttendanceById(
            @PathVariable Long id) {

        return attendanceService.getAttendanceById(id);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/employee/{employeeId}")
    public List<AttendanceResponseDTO> getEmployeeAttendance(
            @PathVariable Long employeeId) {

        return attendanceService.getEmployeeAttendance(employeeId);
    }
}