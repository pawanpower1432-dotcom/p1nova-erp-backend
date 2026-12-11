package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoAttendanceDTO;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.service.demo.DemoAttendanceService;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class DemoAttendanceServiceImpl
        implements DemoAttendanceService {

    private final List<DemoAttendanceDTO> attendanceRecords =
            List.of(

                    new DemoAttendanceDTO(
                            1L, 1001L, "P1N-1001",
                            "Rahul Sharma", "Engineering",
                            LocalDate.of(2026, 12, 10),
                            LocalTime.of(9, 0),
                            LocalTime.of(18, 0),
                            "PRESENT", "9h 00m"
                    ),

                    new DemoAttendanceDTO(
                            2L, 1002L, "P1N-1002",
                            "Arjun Kumar", "Engineering",
                            LocalDate.of(2026, 12, 10),
                            LocalTime.of(9, 35),
                            LocalTime.of(18, 0),
                            "LATE", "8h 25m"
                    ),

                    new DemoAttendanceDTO(
                            3L, 1003L, "P1N-1003",
                            "Priya Reddy", "Engineering",
                            LocalDate.of(2026, 12, 10),
                            LocalTime.of(8, 55),
                            LocalTime.of(17, 55),
                            "PRESENT", "9h 00m"
                    ),

                    new DemoAttendanceDTO(
                            4L, 1004L, "P1N-1004",
                            "Kiran Rao", "Engineering",
                            LocalDate.of(2026, 12, 10),
                            null,
                            null,
                            "ABSENT", "0h 00m"
                    ),

                    new DemoAttendanceDTO(
                            5L, 1010L, "P1N-1010",
                            "Divya Sharma", "Human Resources",
                            LocalDate.of(2026, 12, 10),
                            LocalTime.of(9, 10),
                            LocalTime.of(18, 10),
                            "PRESENT", "9h 00m"
                    ),

                    new DemoAttendanceDTO(
                            6L, 1013L, "P1N-1013",
                            "Suresh Reddy", "Finance",
                            LocalDate.of(2026, 12, 10),
                            LocalTime.of(9, 45),
                            null,
                            "LATE", "In Progress"
                    ),

                    new DemoAttendanceDTO(
                            7L, 1016L, "P1N-1016",
                            "Karthik Rao", "Sales",
                            LocalDate.of(2026, 12, 10),
                            LocalTime.of(8, 50),
                            LocalTime.of(17, 50),
                            "PRESENT", "9h 00m"
                    )
            );

    @Override
    public List<DemoAttendanceDTO> getAllAttendance() {
        return attendanceRecords;
    }

    @Override
    public DemoAttendanceDTO getAttendanceById(Long id) {

        return attendanceRecords.stream()
                .filter(record -> record.id().equals(id))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Demo attendance record not found with ID: " + id
                        )
                );
    }

    @Override
    public List<DemoAttendanceDTO> getEmployeeAttendance(
            Long employeeId) {

        List<DemoAttendanceDTO> records =
                attendanceRecords.stream()
                        .filter(record ->
                                record.employeeId().equals(employeeId))
                        .toList();

        if (records.isEmpty()) {
            throw new ResourceNotFoundException(
                    "Demo attendance not found for employee ID: "
                            + employeeId
            );
        }

        return records;
    }
}