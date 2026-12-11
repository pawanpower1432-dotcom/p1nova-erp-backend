package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.NotificationResponseDTO;
import com.p1nova.erp.entity.Notification;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.NotificationRepository;
import com.p1nova.erp.repository.UserRepository;
import com.p1nova.erp.service.NotificationService;
import com.p1nova.erp.entity.Employee;
import java.time.LocalDateTime;
import com.p1nova.erp.entity.User;
import com.p1nova.erp.enums.Role;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    private final NotificationRepository notificationRepository;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public List<NotificationResponseDTO> getEmployeeNotifications(
            Long employeeId) {

        User user = getCurrentUser();

        if (user.getRole() == Role.EMPLOYEE
                || user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null
                    || !user.getEmployee()
                    .getId()
                    .equals(employeeId)) {

                throw new org.springframework.security.access.AccessDeniedException(
                        "You can access only your own notifications");
            }
        }

        return notificationRepository
                .findByEmployeeIdOrderByCreatedAtDesc(employeeId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public List<NotificationResponseDTO> getUnreadNotifications(
            Long employeeId) {

        User user = getCurrentUser();

        if (user.getRole() == Role.EMPLOYEE
                || user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null
                    || !user.getEmployee()
                    .getId()
                    .equals(employeeId)) {

                throw new org.springframework.security.access.AccessDeniedException(
                        "You can access only your own notifications");
            }
        }

        return notificationRepository
                .findByEmployeeIdAndIsReadFalseOrderByCreatedAtDesc(employeeId)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public long getUnreadCount(Long employeeId) {

        User user = getCurrentUser();

        if (user.getRole() == Role.EMPLOYEE
                || user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null
                    || !user.getEmployee()
                    .getId()
                    .equals(employeeId)) {

                throw new org.springframework.security.access.AccessDeniedException(
                        "You can access only your own notifications");
            }
        }

        return notificationRepository
                .countByEmployeeIdAndIsReadFalse(employeeId);
    }

    @Override
    public void markAsRead(Long notificationId) {

        Notification notification =
                notificationRepository.findById(notificationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Notification not found"));

        User user = getCurrentUser();

        if ((user.getRole() == Role.EMPLOYEE
                || user.getRole() == Role.TEAM_LEAD)
                && (user.getEmployee() == null
                || !user.getEmployee().getId()
                .equals(notification.getEmployee().getId()))) {

            throw new AccessDeniedException(
                    "You can mark only your own notifications as read");
        }

        if (notification.isRead()) {
            return;
        }

        notification.setRead(true);

        notificationRepository.save(notification);
    }

    @Override
    public NotificationResponseDTO createNotification(
            Long employeeId,
            String title,
            String message) {

        Notification notification = new Notification();

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found"));

        notification.setEmployee(employee);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());

        Notification saved =
                notificationRepository.save(notification);

        return mapToDTO(saved);
    }

    private NotificationResponseDTO mapToDTO(
            Notification notification) {

        return new NotificationResponseDTO(
                notification.getId(),
                notification.getEmployee().getId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new org.springframework.security.access.AccessDeniedException(
                    "Authentication required");
        }

        return userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));
    }
}