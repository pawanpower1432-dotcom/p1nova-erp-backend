package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoNotificationDTO;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.service.demo.DemoNotificationService;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DemoNotificationServiceImpl
        implements DemoNotificationService {

    private final List<DemoNotificationDTO> notifications =
            List.of(

                    new DemoNotificationDTO(
                            1L, 101L,
                            "Leave Request Approved",
                            "Your casual leave request has been approved.",
                            false,
                            LocalDateTime.of(2026, 12, 10, 9, 30)
                    ),

                    new DemoNotificationDTO(
                            2L, 101L,
                            "Attendance Reminder",
                            "Please ensure your attendance is updated.",
                            true,
                            LocalDateTime.of(2026, 12, 9, 10, 15)
                    ),

                    new DemoNotificationDTO(
                            3L, 102L,
                            "Payroll Generated",
                            "Your monthly payroll has been generated.",
                            false,
                            LocalDateTime.of(2026, 12, 8, 11, 0)
                    ),

                    new DemoNotificationDTO(
                            4L, 102L,
                            "Holiday Announcement",
                            "A company holiday has been announced.",
                            true,
                            LocalDateTime.of(2026, 12, 7, 14, 20)
                    ),

                    new DemoNotificationDTO(
                            5L, 103L,
                            "Profile Update",
                            "Please review your employee profile details.",
                            false,
                            LocalDateTime.of(2026, 12, 6, 9, 45)
                    ),

                    new DemoNotificationDTO(
                            6L, 103L,
                            "Meeting Reminder",
                            "Your team meeting is scheduled for tomorrow.",
                            true,
                            LocalDateTime.of(2026, 12, 5, 16, 30)
                    ),

                    new DemoNotificationDTO(
                            7L, 104L,
                            "Leave Request Pending",
                            "Your leave request is waiting for approval.",
                            false,
                            LocalDateTime.of(2026, 12, 4, 12, 10)
                    ),

                    new DemoNotificationDTO(
                            8L, 104L,
                            "Welcome to P1NOVA",
                            "Welcome! Your employee account is ready.",
                            true,
                            LocalDateTime.of(2026, 12, 3, 9, 0)
                    ),

                    new DemoNotificationDTO(
                            9L, 105L,
                            "Document Verification",
                            "Your submitted documents have been verified.",
                            false,
                            LocalDateTime.of(2026, 12, 2, 13, 25)
                    ),

                    new DemoNotificationDTO(
                            10L, 105L,
                            "System Maintenance",
                            "Scheduled system maintenance notification.",
                            true,
                            LocalDateTime.of(2026, 12, 1, 17, 40)
                    )
            );

    @Override
    public List<DemoNotificationDTO> getAllDemoNotifications() {

        return notifications;
    }

    @Override
    public List<DemoNotificationDTO> getDemoNotificationsByEmployeeId(
            Long employeeId) {

        List<DemoNotificationDTO> result = notifications.stream()
                .filter(notification ->
                        notification.getEmployeeId().equals(employeeId))
                .toList();

        if (result.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Demo notifications not found for employee id: "
                            + employeeId);
        }

        return result;
    }

    @Override
    public long getDemoUnreadCount(Long employeeId) {

        return notifications.stream()
                .filter(notification ->
                        notification.getEmployeeId().equals(employeeId))
                .filter(notification -> !notification.isRead())
                .count();
    }
}