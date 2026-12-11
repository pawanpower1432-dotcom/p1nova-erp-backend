package com.p1nova.erp.repository;

import com.p1nova.erp.entity.Attendance;
import com.p1nova.erp.enums.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    Optional<Attendance> findByEmployeeIdAndAttendanceDate(
            Long employeeId,
            LocalDate attendanceDate
    );

    List<Attendance> findByEmployeeId(Long employeeId);

    List<Attendance> findByEmployeeIdAndAttendanceDateBetween(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate
    );

    long countByAttendanceDateAndStatus(
            LocalDate attendanceDate,
            AttendanceStatus status
    );

    // Monthly late count for an employee
    long countByEmployeeIdAndAttendanceDateBetweenAndLateTrue(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate
    );

    List<Attendance> findByAttendanceDateAndCheckInIsNotNullAndCheckOutIsNull(
            LocalDate attendanceDate
    );
}