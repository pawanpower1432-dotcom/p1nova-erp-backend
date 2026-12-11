package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoPayrollDTO;
import com.p1nova.erp.exception.ResourceNotFoundException;

import com.p1nova.erp.service.demo.DemoPayrollService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class DemoPayrollServiceImpl implements DemoPayrollService {

    private final List<DemoPayrollDTO> demoPayrollRecords = List.of(

            new DemoPayrollDTO(
                    1L, 1001L, "P1N-1001", "Rahul Sharma",
                    "Engineering", "Software Engineer", "December 2026",
                    new BigDecimal("45000.00"),
                    new BigDecimal("8000.00"),
                    new BigDecimal("3000.00"),
                    new BigDecimal("50000.00"),
                    LocalDate.of(2026, 12, 5), "PAID"
            ),

            new DemoPayrollDTO(
                    2L, 1002L, "P1N-1002", "Arjun Kumar",
                    "Engineering", "Java Developer", "December 2026",
                    new BigDecimal("40000.00"),
                    new BigDecimal("6000.00"),
                    new BigDecimal("2500.00"),
                    new BigDecimal("43500.00"),
                    LocalDate.of(2026, 12, 5), "PAID"
            ),

            new DemoPayrollDTO(
                    3L, 1003L, "P1N-1003", "Priya Reddy",
                    "Engineering", "Senior Developer", "December 2026",
                    new BigDecimal("55000.00"),
                    new BigDecimal("10000.00"),
                    new BigDecimal("4000.00"),
                    new BigDecimal("61000.00"),
                    LocalDate.of(2026, 12, 5), "PAID"
            ),

            new DemoPayrollDTO(
                    4L, 1010L, "P1N-1010", "Divya Sharma",
                    "HR", "HR Executive", "December 2026",
                    new BigDecimal("35000.00"),
                    new BigDecimal("5000.00"),
                    new BigDecimal("2000.00"),
                    new BigDecimal("38000.00"),
                    LocalDate.of(2026, 12, 5), "PAID"
            ),

            new DemoPayrollDTO(
                    5L, 1013L, "P1N-1013", "Suresh Reddy",
                    "Finance", "Accountant", "December 2026",
                    new BigDecimal("38000.00"),
                    new BigDecimal("5000.00"),
                    new BigDecimal("2500.00"),
                    new BigDecimal("40500.00"),
                    null, "PENDING"
            ),

            new DemoPayrollDTO(
                    6L, 1016L, "P1N-1016", "Karthik Rao",
                    "Sales", "Sales Executive", "December 2026",
                    new BigDecimal("32000.00"),
                    new BigDecimal("7000.00"),
                    new BigDecimal("2000.00"),
                    new BigDecimal("37000.00"),
                    null, "PENDING"
            ),

            new DemoPayrollDTO(
                    7L, 1004L, "P1N-1004", "Kiran Rao",
                    "Engineering", "QA Engineer", "November 2026",
                    new BigDecimal("42000.00"),
                    new BigDecimal("6000.00"),
                    new BigDecimal("3000.00"),
                    new BigDecimal("45000.00"),
                    LocalDate.of(2026, 12, 5), "PAID"
            )
    );

    @Override
    public List<DemoPayrollDTO> getAllDemoPayroll() {
        return demoPayrollRecords;
    }

    @Override
    public DemoPayrollDTO getDemoPayrollById(Long id) {
        return demoPayrollRecords.stream()
                .filter(payroll -> payroll.id().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demo payroll record not found with id: " + id
                        )
                );
    }

    @Override
    public List<DemoPayrollDTO> getEmployeeDemoPayroll(Long employeeId) {
        List<DemoPayrollDTO> records = demoPayrollRecords.stream()
                .filter(payroll -> payroll.employeeId().equals(employeeId))
                .toList();

        if (records.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Demo payroll records not found for employee id: " + employeeId
            );
        }

        return records;
    }
}