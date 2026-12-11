package com.p1nova.erp.dto.demo;

import java.time.LocalDateTime;

public class DemoAuditLogDTO {

    private final Long id;
    private final String username;
    private final String action;
    private final String module;
    private final String entityName;
    private final Long entityId;
    private final String description;
    private final LocalDateTime timestamp;

    public DemoAuditLogDTO(
            Long id,
            String username,
            String action,
            String module,
            String entityName,
            Long entityId,
            String description,
            LocalDateTime timestamp) {

        this.id = id;
        this.username = username;
        this.action = action;
        this.module = module;
        this.entityName = entityName;
        this.entityId = entityId;
        this.description = description;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getAction() {
        return action;
    }

    public String getModule() {
        return module;
    }

    public String getEntityName() {
        return entityName;
    }

    public Long getEntityId() {
        return entityId;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}