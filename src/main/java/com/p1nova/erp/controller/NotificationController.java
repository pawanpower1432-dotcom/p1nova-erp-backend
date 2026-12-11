package com.p1nova.erp.controller;

import com.p1nova.erp.dto.NotificationResponseDTO;
import com.p1nova.erp.service.NotificationService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@SecurityRequirement(name = "BearerAuth")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/employee/{employeeId}")
    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    public List<NotificationResponseDTO> getEmployeeNotifications(
            @PathVariable Long employeeId) {

        return notificationService
                .getEmployeeNotifications(employeeId);
    }

    @GetMapping("/employee/{employeeId}/unread")
    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    public List<NotificationResponseDTO> getUnreadNotifications(
            @PathVariable Long employeeId) {

        return notificationService
                .getUnreadNotifications(employeeId);
    }

    @GetMapping("/employee/{employeeId}/unread-count")
    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    public long getUnreadCount(
            @PathVariable Long employeeId) {

        return notificationService
                .getUnreadCount(employeeId);
    }

    @PutMapping("/{id}/read")
    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    public String markAsRead(
            @PathVariable Long id) {

        notificationService.markAsRead(id);

        return "Notification marked as read";
    }
}