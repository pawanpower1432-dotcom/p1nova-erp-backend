package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoAuditLogDTO;
import com.p1nova.erp.service.demo.DemoAuditLogService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/audit-logs")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoAuditLogController {

    @Autowired
    private DemoAuditLogService demoAuditLogService;

    @GetMapping
    public List<DemoAuditLogDTO> getAllDemoAuditLogs() {
        return demoAuditLogService.getAllDemoAuditLogs();
    }

    @GetMapping("/{id}")
    public DemoAuditLogDTO getDemoAuditLogById(
            @PathVariable Long id) {
        return demoAuditLogService.getDemoAuditLogById(id);
    }
}