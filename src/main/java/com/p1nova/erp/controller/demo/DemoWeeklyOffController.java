package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoWeeklyOffDTO;
import com.p1nova.erp.service.demo.DemoWeeklyOffService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/demo/weekly-off")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoWeeklyOffController {

    private final DemoWeeklyOffService demoWeeklyOffService;

    public DemoWeeklyOffController(
            DemoWeeklyOffService demoWeeklyOffService) {
        this.demoWeeklyOffService = demoWeeklyOffService;
    }

    @GetMapping
    public List<DemoWeeklyOffDTO> getWeeklyOff(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate weekStartDate) {

        return demoWeeklyOffService.getWeeklyOff(weekStartDate);
    }

    @GetMapping("/employee/{employeeId}")
    public DemoWeeklyOffDTO getEmployeeWeeklyOff(
            @PathVariable Long employeeId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate weekStartDate) {

        return demoWeeklyOffService.getEmployeeWeeklyOff(
                employeeId,
                weekStartDate
        );
    }
}