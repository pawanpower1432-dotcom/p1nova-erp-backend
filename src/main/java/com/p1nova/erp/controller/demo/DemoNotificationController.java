package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoNotificationDTO;
import com.p1nova.erp.service.demo.DemoNotificationService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/notifications")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoNotificationController {

    private final DemoNotificationService demoNotificationService;

    public DemoNotificationController(
            DemoNotificationService demoNotificationService) {
        this.demoNotificationService = demoNotificationService;
    }

    @GetMapping
    public List<DemoNotificationDTO> getAllDemoNotifications() {

        return demoNotificationService.getAllDemoNotifications();
    }

    @GetMapping("/employee/{employeeId}")
    public List<DemoNotificationDTO> getDemoNotificationsByEmployeeId(
            @PathVariable Long employeeId) {

        return demoNotificationService
                .getDemoNotificationsByEmployeeId(employeeId);
    }

    @GetMapping("/employee/{employeeId}/unread-count")
    public long getDemoUnreadCount(
            @PathVariable Long employeeId) {

        return demoNotificationService.getDemoUnreadCount(employeeId);
    }
}