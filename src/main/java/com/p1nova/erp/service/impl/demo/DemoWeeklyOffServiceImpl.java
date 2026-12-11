package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoWeeklyOffDTO;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.service.demo.DemoWeeklyOffService;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DemoWeeklyOffServiceImpl implements DemoWeeklyOffService {

    private final List<DemoWeeklyOffDTO> weeklyOffRecords = List.of(

            new DemoWeeklyOffDTO(
                    1L, 1001L, "P1N-1001", "Rahul Sharma",
                    "Engineering",
                    LocalDate.of(2026, 12, 7),
                    LocalDate.of(2026, 12, 13),
                    LocalDate.of(2026, 12, 13),
                    "SUNDAY", "ACTIVE"
            ),

            new DemoWeeklyOffDTO(
                    2L, 1002L, "P1N-1002", "Arjun Kumar",
                    "Engineering",
                    LocalDate.of(2026, 12, 7),
                    LocalDate.of(2026, 12, 13),
                    LocalDate.of(2026, 12, 12),
                    "SATURDAY", "ACTIVE"
            ),

            new DemoWeeklyOffDTO(
                    3L, 1003L, "P1N-1003", "Priya Reddy",
                    "Engineering",
                    LocalDate.of(2026, 12, 7),
                    LocalDate.of(2026, 12, 13),
                    LocalDate.of(2026, 12, 13),
                    "SUNDAY", "ACTIVE"
            ),

            new DemoWeeklyOffDTO(
                    4L, 1010L, "P1N-1010", "Divya Sharma",
                    "HR",
                    LocalDate.of(2026, 12, 7),
                    LocalDate.of(2026, 12, 13),
                    LocalDate.of(2026, 12, 11),
                    "FRIDAY", "ACTIVE"
            ),

            new DemoWeeklyOffDTO(
                    5L, 1013L, "P1N-1013", "Suresh Reddy",
                    "Finance",
                    LocalDate.of(2026, 12, 7),
                    LocalDate.of(2026, 12, 13),
                    LocalDate.of(2026, 12, 12),
                    "SATURDAY", "ACTIVE"
            ),

            new DemoWeeklyOffDTO(
                    6L, 1016L, "P1N-1016", "Karthik Rao",
                    "Sales",
                    LocalDate.of(2026, 12, 7),
                    LocalDate.of(2026, 12, 13),
                    LocalDate.of(2026, 12, 13),
                    "SUNDAY", "ACTIVE"
            ),

            new DemoWeeklyOffDTO(
                    7L, 1004L, "P1N-1004", "Kiran Rao",
                    "Engineering",
                    LocalDate.of(2026, 12, 7),
                    LocalDate.of(2026, 12, 13),
                    LocalDate.of(2026, 12, 10),
                    "THURSDAY", "INACTIVE"
            )
    );

    @Override
    public List<DemoWeeklyOffDTO> getWeeklyOff(LocalDate weekStartDate) {

        return weeklyOffRecords.stream()
                .filter(record -> record.weekStartDate().equals(weekStartDate))
                .toList();
    }

    @Override
    public DemoWeeklyOffDTO getEmployeeWeeklyOff(
            Long employeeId,
            LocalDate weekStartDate) {

        return weeklyOffRecords.stream()
                .filter(record ->
                        record.employeeId().equals(employeeId)
                                && record.weekStartDate().equals(weekStartDate)
                )
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demo weekly off not found for employee ID: " + employeeId
                        )
                );
    }
}