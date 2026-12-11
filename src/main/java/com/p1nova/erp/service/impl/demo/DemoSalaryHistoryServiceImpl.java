package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoSalaryHistoryDTO;

import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.service.demo.DemoSalaryHistoryService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DemoSalaryHistoryServiceImpl implements DemoSalaryHistoryService {

    private final List<DemoSalaryHistoryDTO> salaryHistory = List.of(

            new DemoSalaryHistoryDTO(
                    1L,
                    101L,
                    "Rahul Sharma",
                    35000.0,
                    LocalDate.of(2025, 1, 1),
                    LocalDate.of(2025, 12, 31)
            ),

            new DemoSalaryHistoryDTO(
                    2L,
                    101L,
                    "Rahul Sharma",
                    42000.0,
                    LocalDate.of(2026, 1, 1),
                    null
            ),

            new DemoSalaryHistoryDTO(
                    3L,
                    102L,
                    "Priya Reddy",
                    40000.0,
                    LocalDate.of(2025, 1, 1),
                    LocalDate.of(2025, 12, 31)
            ),

            new DemoSalaryHistoryDTO(
                    4L,
                    102L,
                    "Priya Reddy",
                    48000.0,
                    LocalDate.of(2026, 1, 1),
                    null
            ),

            new DemoSalaryHistoryDTO(
                    5L,
                    103L,
                    "Arjun Kumar",
                    30000.0,
                    LocalDate.of(2025, 6, 1),
                    LocalDate.of(2025, 12, 31)
            ),

            new DemoSalaryHistoryDTO(
                    6L,
                    103L,
                    "Arjun Kumar",
                    36000.0,
                    LocalDate.of(2026, 1, 1),
                    null
            ),

            new DemoSalaryHistoryDTO(
                    7L,
                    104L,
                    "Sneha Rao",
                    55000.0,
                    LocalDate.of(2026, 1, 1),
                    null
            ),

            new DemoSalaryHistoryDTO(
                    8L,
                    105L,
                    "Kiran Patel",
                    45000.0,
                    LocalDate.of(2026, 1, 1),
                    null
            )
    );

    @Override
    public List<DemoSalaryHistoryDTO> getAllDemoSalaryHistory() {
        return salaryHistory;
    }

    @Override
    public DemoSalaryHistoryDTO getDemoSalaryHistoryById(Long id) {
        return salaryHistory.stream()
                .filter(salary -> salary.getId().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demo salary history not found with id: " + id
                        )
                );
    }

    @Override
    public List<DemoSalaryHistoryDTO> getDemoSalaryHistoryByEmployeeId(Long employeeId) {
        return salaryHistory.stream()
                .filter(salary -> salary.getEmployeeId().equals(employeeId))
                .toList();
    }

    @Override
    public DemoSalaryHistoryDTO getCurrentDemoSalaryByEmployeeId(Long employeeId) {
        return salaryHistory.stream()
                .filter(salary -> salary.getEmployeeId().equals(employeeId))
                .filter(salary -> salary.getEffectiveTo() == null)
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Current demo salary not found for employee id: " + employeeId
                        )
                );
    }
}