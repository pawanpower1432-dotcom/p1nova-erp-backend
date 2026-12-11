package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoHolidayDTO;
import com.p1nova.erp.service.demo.DemoHolidayService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/holidays")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoHolidayController {

    @Autowired
    private DemoHolidayService demoHolidayService;

    @GetMapping
    public List<DemoHolidayDTO> getAllDemoHolidays() {
        return demoHolidayService.getAllDemoHolidays();
    }

    @GetMapping("/{id}")
    public DemoHolidayDTO getDemoHolidayById(
            @PathVariable Long id) {
        return demoHolidayService.getDemoHolidayById(id);
    }
}