package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoDepartmentDTO;
import com.p1nova.erp.service.demo.DemoDepartmentService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/departments")
public class DemoDepartmentController {

    private final DemoDepartmentService demoDepartmentService;

    public DemoDepartmentController(
            DemoDepartmentService demoDepartmentService) {
        this.demoDepartmentService = demoDepartmentService;
    }

    @GetMapping
    @PreAuthorize("hasRole('DEMO_VIEWER')")
    public List<DemoDepartmentDTO> getAllDepartments() {
        return demoDepartmentService.getAllDepartments();
    }
}