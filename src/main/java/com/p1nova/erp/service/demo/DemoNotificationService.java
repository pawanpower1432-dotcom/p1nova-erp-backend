package com.p1nova.erp.service.demo;

import com.p1nova.erp.dto.demo.DemoNotificationDTO;

import java.util.List;

public interface DemoNotificationService {

    List<DemoNotificationDTO> getAllDemoNotifications();

    List<DemoNotificationDTO> getDemoNotificationsByEmployeeId(
            Long employeeId);

    long getDemoUnreadCount(Long employeeId);
}