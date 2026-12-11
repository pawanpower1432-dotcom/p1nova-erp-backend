package com.p1nova.erp.service;

import com.p1nova.erp.dto.NotificationResponseDTO;

import java.util.List;

public interface NotificationService {

    List<NotificationResponseDTO> getEmployeeNotifications(Long employeeId);

    List<NotificationResponseDTO> getUnreadNotifications(Long employeeId);

    long getUnreadCount(Long employeeId);

    void markAsRead(Long notificationId);

    @SuppressWarnings("UnusedReturnValue")
    NotificationResponseDTO createNotification(
            Long employeeId,
            String title,
            String message
    );
}