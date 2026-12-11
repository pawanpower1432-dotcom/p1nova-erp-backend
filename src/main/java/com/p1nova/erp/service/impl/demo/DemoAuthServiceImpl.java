package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoAuthUserDTO;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.service.demo.DemoAuthService;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DemoAuthServiceImpl implements DemoAuthService {

    private final List<DemoAuthUserDTO> demoUsers = List.of(

            new DemoAuthUserDTO(
                    1L, "rahul.sharma", "Rahul Sharma",
                    "rahul.demo@p1nova.com", "Engineering",
                    "MANAGER", "ACTIVE",
                    LocalDateTime.of(2026, 12, 10, 9, 15)
            ),

            new DemoAuthUserDTO(
                    2L, "arjun.kumar", "Arjun Kumar",
                    "arjun.demo@p1nova.com", "Engineering",
                    "EMPLOYEE", "ACTIVE",
                    LocalDateTime.of(2026, 12, 10, 9, 35)
            ),

            new DemoAuthUserDTO(
                    3L, "priya.reddy", "Priya Reddy",
                    "priya.demo@p1nova.com", "Engineering",
                    "TEAM_LEAD", "ACTIVE",
                    LocalDateTime.of(2026, 12, 10, 8, 55)
            ),

            new DemoAuthUserDTO(
                    4L, "divya.sharma", "Divya Sharma",
                    "divya.demo@p1nova.com", "HR",
                    "HR", "ACTIVE",
                    LocalDateTime.of(2026, 12, 10, 9, 10)
            ),

            new DemoAuthUserDTO(
                    5L, "suresh.reddy", "Suresh Reddy",
                    "suresh.demo@p1nova.com", "Finance",
                    "EMPLOYEE", "ACTIVE",
                    LocalDateTime.of(2026, 12, 10, 9, 45)
            ),

            new DemoAuthUserDTO(
                    6L, "karthik.rao", "Karthik Rao",
                    "karthik.demo@p1nova.com", "Sales",
                    "EMPLOYEE", "INACTIVE",
                    LocalDateTime.of(2026, 12, 9, 17, 30)
            ),

            new DemoAuthUserDTO(
                    7L, "admin.demo", "Demo Administrator",
                    "admin.demo@p1nova.com", "Administration",
                    "CEO", "ACTIVE",
                    LocalDateTime.of(2026, 12, 10, 8, 30)
            )
    );

    @Override
    public List<DemoAuthUserDTO> getAllDemoUsers() {
        return demoUsers;
    }

    @Override
    public DemoAuthUserDTO getDemoUserById(Long userId) {

        return demoUsers.stream()
                .filter(user -> user.id().equals(userId))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demo user not found with ID: " + userId
                        )
                );
    }
}