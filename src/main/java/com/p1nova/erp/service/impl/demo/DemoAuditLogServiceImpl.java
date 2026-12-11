package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoAuditLogDTO;
import com.p1nova.erp.exception.ResourceNotFoundException;

import com.p1nova.erp.service.demo.DemoAuditLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DemoAuditLogServiceImpl implements DemoAuditLogService {

    private final List<DemoAuditLogDTO> auditLogs = List.of(

            new DemoAuditLogDTO(
                    1L,
                    "admin@p1nova.com",
                    "LOGIN",
                    "AUTH",
                    "User",
                    1L,
                    "Administrator logged into the system",
                    LocalDateTime.of(2026, 12, 10, 9, 15)
            ),

            new DemoAuditLogDTO(
                    2L,
                    "rahul@p1nova.com",
                    "CREATE",
                    "EMPLOYEE",
                    "Employee",
                    101L,
                    "New employee Rahul Sharma created",
                    LocalDateTime.of(2026, 12, 10, 10, 20)
            ),

            new DemoAuditLogDTO(
                    3L,
                    "priya@p1nova.com",
                    "UPDATE",
                    "DEPARTMENT",
                    "Department",
                    2L,
                    "Department information updated",
                    LocalDateTime.of(2026, 12, 10, 11, 30)
            ),

            new DemoAuditLogDTO(
                    4L,
                    "hr@p1nova.com",
                    "CREATE",
                    "LEAVE",
                    "LeaveRequest",
                    15L,
                    "Employee leave request submitted",
                    LocalDateTime.of(2026, 12, 10, 12, 10)
            ),

            new DemoAuditLogDTO(
                    5L,
                    "manager@p1nova.com",
                    "UPDATE",
                    "ATTENDANCE",
                    "Attendance",
                    45L,
                    "Attendance record updated",
                    LocalDateTime.of(2026, 12, 10, 13, 25)
            ),

            new DemoAuditLogDTO(
                    6L,
                    "admin@p1nova.com",
                    "DELETE",
                    "TEAM",
                    "Team",
                    4L,
                    "Demo team record removal recorded in audit history",
                    LocalDateTime.of(2026, 12, 10, 14, 40)
            ),

            new DemoAuditLogDTO(
                    7L,
                    "hr@p1nova.com",
                    "CREATE",
                    "PAYROLL",
                    "Payroll",
                    25L,
                    "Monthly payroll record generated",
                    LocalDateTime.of(2026, 12, 10, 15, 15)
            ),

            new DemoAuditLogDTO(
                    8L,
                    "rahul@p1nova.com",
                    "VIEW",
                    "SALARY",
                    "SalaryHistory",
                    2L,
                    "Employee salary history viewed",
                    LocalDateTime.of(2026, 12, 10, 16, 30)
            ),

            new DemoAuditLogDTO(
                    9L,
                    "manager@p1nova.com",
                    "UPDATE",
                    "EMPLOYEE",
                    "Employee",
                    103L,
                    "Employee profile information updated",
                    LocalDateTime.of(2026, 12, 10, 17, 10)
            ),

            new DemoAuditLogDTO(
                    10L,
                    "admin@p1nova.com",
                    "LOGOUT",
                    "AUTH",
                    "User",
                    1L,
                    "Administrator logged out of the system",
                    LocalDateTime.of(2026, 12, 10, 18, 0)
            )
    );

    @Override
    public List<DemoAuditLogDTO> getAllDemoAuditLogs() {
        return auditLogs;
    }

    @Override
    public DemoAuditLogDTO getDemoAuditLogById(Long id) {
        return auditLogs.stream()
                .filter(log -> log.getId().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demo audit log not found with id: " + id
                        )
                );
    }
}