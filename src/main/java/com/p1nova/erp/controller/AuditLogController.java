package com.p1nova.erp.controller;

import com.p1nova.erp.dto.AuditLogResponseDTO;
import com.p1nova.erp.service.AuditLogService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
@SecurityRequirement(name = "BearerAuth")
public class AuditLogController {

    @Autowired
    private AuditLogService auditLogService;

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @GetMapping
    public List<AuditLogResponseDTO> getAllAuditLogs() {

        return auditLogService.getAllAuditLogs();
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @GetMapping("/{id}")
    public AuditLogResponseDTO getAuditLogById(
            @PathVariable Long id) {

        return auditLogService.getAuditLogById(id);
    }
}