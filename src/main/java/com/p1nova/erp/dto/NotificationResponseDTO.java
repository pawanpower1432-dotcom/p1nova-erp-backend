package com.p1nova.erp.dto;

import java.time.LocalDateTime;
import lombok.Getter;

@Getter
public class NotificationResponseDTO {

    private final Long id;
    private final Long employeeId;
    private final String title;
    private final String message;
    private final boolean read;
    private final LocalDateTime createdAt;

    public NotificationResponseDTO(
            Long id,
            Long employeeId,
            String title,
            String message,
            boolean read,
            LocalDateTime createdAt) {

        this.id = id;
        this.employeeId = employeeId;
        this.title = title;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt;
    }

}