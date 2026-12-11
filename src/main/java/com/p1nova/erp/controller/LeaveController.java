package com.p1nova.erp.controller;

import com.p1nova.erp.dto.LeaveRequestDTO;
import com.p1nova.erp.dto.LeaveResponseDTO;
import com.p1nova.erp.service.LeaveService;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
@SecurityRequirement(name = "BearerAuth")
public class LeaveController {

    @Autowired
    private LeaveService leaveService;

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @PostMapping
    public LeaveResponseDTO applyLeave(
            @Valid @RequestBody LeaveRequestDTO request) {

        return leaveService.applyLeave(request);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping
    public List<LeaveResponseDTO> getAllLeaves() {

        return leaveService.getAllLeaves();
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/{id}")
    public LeaveResponseDTO getLeaveById(
            @PathVariable Long id) {

        return leaveService.getLeaveById(id);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/employee/{employeeId}")
    public List<LeaveResponseDTO> getEmployeeLeaves(
            @PathVariable Long employeeId) {

        return leaveService.getEmployeeLeaves(employeeId);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @PutMapping("/{id}/approve")
    public LeaveResponseDTO approveLeave(
            @PathVariable Long id) {

        return leaveService.approveLeave(id);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @PutMapping("/{id}/reject")
    public LeaveResponseDTO rejectLeave(
            @PathVariable Long id) {

        return leaveService.rejectLeave(id);
    }
}