package com.p1nova.erp.repository;

import com.p1nova.erp.entity.WeeklyOffSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface WeeklyOffScheduleRepository
        extends JpaRepository<WeeklyOffSchedule, Long> {

    List<WeeklyOffSchedule> findByWeekStartDate(LocalDate weekStartDate);

    Optional<WeeklyOffSchedule> findByEmployeeIdAndWeekStartDate(
            Long employeeId,
            LocalDate weekStartDate
    );

    List<WeeklyOffSchedule> findByEmployeeIdAndWeekStartDateBetween(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate
    );
}