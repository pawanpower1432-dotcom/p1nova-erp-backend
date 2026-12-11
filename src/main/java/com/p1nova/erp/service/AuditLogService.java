package com.p1nova.erp.service;

import com.p1nova.erp.dto.AuditLogResponseDTO;

import java.util.List;

public interface AuditLogService {

    @SuppressWarnings("UnusedReturnValue")
    AuditLogResponseDTO createAuditLog(
            String username,
            String action,
            String module,
            String entityName,
            Long entityId,
            String description
    );

    List<AuditLogResponseDTO> getAllAuditLogs();

    AuditLogResponseDTO getAuditLogById(Long id);
}