package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoLeaveDTO;
import com.p1nova.erp.enums.LeaveStatus;
import com.p1nova.erp.enums.LeaveType;

import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.service.demo.DemoLeaveService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DemoLeaveServiceImpl implements DemoLeaveService {

    private final List<DemoLeaveDTO> demoLeaves = List.of(

            new DemoLeaveDTO(
                    1L, 1001L, "Rahul Sharma",
                    LeaveType.CASUAL,
                    LocalDate.of(2026, 12, 14),
                    LocalDate.of(2026, 12, 15),
                    "Personal work",
                    LeaveStatus.PENDING,
                    LocalDateTime.of(2026, 12, 10, 9, 15)
            ),

            new DemoLeaveDTO(
                    2L, 1002L, "Arjun Kumar",
                    LeaveType.SICK,
                    LocalDate.of(2026, 12, 8),
                    LocalDate.of(2026, 12, 9),
                    "Fever and health issues",
                    LeaveStatus.APPROVED,
                    LocalDateTime.of(2026, 12, 5, 10, 30)
            ),

            new DemoLeaveDTO(
                    3L, 1003L, "Priya Reddy",
                    LeaveType.EARNED,
                    LocalDate.of(2026, 12, 18),
                    LocalDate.of(2026, 12, 20),
                    "Family vacation",
                    LeaveStatus.PENDING,
                    LocalDateTime.of(2026, 12, 9, 11, 20)
            ),

            new DemoLeaveDTO(
                    4L, 1010L, "Divya Sharma",
                    LeaveType.CASUAL,
                    LocalDate.of(2026, 12, 3),
                    LocalDate.of(2026, 12, 3),
                    "Personal appointment",
                    LeaveStatus.APPROVED,
                    LocalDateTime.of(2026, 12, 1, 9, 45)
            ),

            new DemoLeaveDTO(
                    5L, 1013L, "Suresh Reddy",
                    LeaveType.UNPAID,
                    LocalDate.of(2026, 12, 22),
                    LocalDate.of(2026, 12, 23),
                    "Personal commitment",
                    LeaveStatus.REJECTED,
                    LocalDateTime.of(2026, 12, 10, 14, 10)
            ),

            new DemoLeaveDTO(
                    6L, 1016L, "Karthik Rao",
                    LeaveType.SICK,
                    LocalDate.of(2026, 12, 10),
                    LocalDate.of(2026, 12, 11),
                    "Medical rest",
                    LeaveStatus.PENDING,
                    LocalDateTime.of(2026, 12, 10, 8, 50)
            ),

            new DemoLeaveDTO(
                    7L, 1004L, "Kiran Rao",
                    LeaveType.EARNED,
                    LocalDate.of(2026, 11, 20),
                    LocalDate.of(2026, 11, 22),
                    "Personal travel",
                    LeaveStatus.APPROVED,
                    LocalDateTime.of(2026, 11, 15, 12, 0)
            )
    );

    @Override
    public List<DemoLeaveDTO> getAllDemoLeaves() {
        return demoLeaves;
    }

    @Override
    public DemoLeaveDTO getDemoLeaveById(Long id) {
        return demoLeaves.stream()
                .filter(leave -> leave.id().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demo leave record not found with id: " + id
                        )
                );
    }

    @Override
    public List<DemoLeaveDTO> getEmployeeDemoLeaves(Long employeeId) {
        List<DemoLeaveDTO> records = demoLeaves.stream()
                .filter(leave -> leave.employeeId().equals(employeeId))
                .toList();

        if (records.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Demo leave records not found for employee id: " + employeeId
            );
        }

        return records;
    }
}