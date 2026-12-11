package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoEmployeeDTO;
import com.p1nova.erp.service.demo.DemoEmployeeService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/demo/employees")
public class DemoEmployeeController {

    private final DemoEmployeeService demoEmployeeService;

    public DemoEmployeeController(
            DemoEmployeeService demoEmployeeService) {

        this.demoEmployeeService = demoEmployeeService;
    }

    @GetMapping
    @PreAuthorize("hasRole('DEMO_VIEWER')")
    public List<DemoEmployeeDTO> getAllEmployees() {

        return demoEmployeeService.getAllEmployees();
    }
}