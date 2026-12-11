package com.p1nova.erp.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLogResponseDTO {

    private Long id;

    private String username;

    private String action;

    private String module;

    private String entityName;

    private Long entityId;

    private String description;

    private LocalDateTime timestamp;
}