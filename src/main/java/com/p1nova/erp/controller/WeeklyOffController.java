package com.p1nova.erp.controller;

import com.p1nova.erp.dto.WeeklyOffResponseDTO;
import com.p1nova.erp.service.WeeklyOffService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/weekly-off")
@SecurityRequirement(name = "BearerAuth")
public class WeeklyOffController {

    @Autowired
    private WeeklyOffService weeklyOffService;

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @PostMapping("/generate")
    public List<WeeklyOffResponseDTO> generateWeeklyOff(
            @RequestParam LocalDate weekStartDate) {

        return weeklyOffService.generateWeeklyOff(
                weekStartDate
        );
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD')")
    @GetMapping
    public List<WeeklyOffResponseDTO> getWeeklyOff(
            @RequestParam LocalDate weekStartDate) {

        return weeklyOffService.getWeeklyOff(
                weekStartDate
        );
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/employee/{employeeId}")
    public WeeklyOffResponseDTO getEmployeeWeeklyOff(
            @PathVariable Long employeeId,
            @RequestParam LocalDate weekStartDate) {

        return weeklyOffService.getEmployeeWeeklyOff(
                employeeId,
                weekStartDate
        );
    }
}