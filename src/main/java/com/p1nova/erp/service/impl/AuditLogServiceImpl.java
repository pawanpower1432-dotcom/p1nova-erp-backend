package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.AuditLogResponseDTO;
import com.p1nova.erp.entity.AuditLog;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.AuditLogRepository;
import com.p1nova.erp.service.AuditLogService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogServiceImpl implements AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Override
    public AuditLogResponseDTO createAuditLog(
            String username,
            String action,
            String module,
            String entityName,
            Long entityId,
            String description) {

        AuditLog auditLog = AuditLog.builder()
                .username(username)
                .action(action)
                .module(module)
                .entityName(entityName)
                .entityId(entityId)
                .description(description)
                .timestamp(LocalDateTime.now())
                .build();

        AuditLog saved = auditLogRepository.save(auditLog);

        return mapToDTO(saved);
    }

    @Override
    public List<AuditLogResponseDTO> getAllAuditLogs() {

        return auditLogRepository
                .findAllByOrderByTimestampDesc()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public AuditLogResponseDTO getAuditLogById(Long id) {

        AuditLog auditLog = auditLogRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Audit log not found"));

        return mapToDTO(auditLog);
    }

    private AuditLogResponseDTO mapToDTO(AuditLog auditLog) {

        return AuditLogResponseDTO.builder()
                .id(auditLog.getId())
                .username(auditLog.getUsername())
                .action(auditLog.getAction())
                .module(auditLog.getModule())
                .entityName(auditLog.getEntityName())
                .entityId(auditLog.getEntityId())
                .description(auditLog.getDescription())
                .timestamp(auditLog.getTimestamp())
                .build();
    }
}