package com.p1nova.erp.repository;

import com.p1nova.erp.entity.SalaryHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface SalaryHistoryRepository
        extends JpaRepository<SalaryHistory, Long> {

    List<SalaryHistory> findByEmployeeIdOrderByEffectiveFromDesc(
            Long employeeId);

    Optional<SalaryHistory>
    findFirstByEmployeeIdOrderByEffectiveFromDesc(
            Long employeeId);

    Optional<SalaryHistory>
    findByEmployeeIdAndEffectiveFrom(
            Long employeeId,
            LocalDate effectiveFrom);

    Optional<SalaryHistory>
    findFirstByEmployeeIdAndEffectiveFromLessThanEqualOrderByEffectiveFromDesc(
            Long employeeId,
            LocalDate payrollMonth);
}