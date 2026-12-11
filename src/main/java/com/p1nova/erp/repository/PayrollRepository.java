package com.p1nova.erp.repository;

import com.p1nova.erp.entity.Payroll;
import com.p1nova.erp.enums.PayrollStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PayrollRepository
        extends JpaRepository<Payroll, Long> {

    Optional<Payroll> findByEmployeeIdAndPayrollMonth(
            Long employeeId,
            LocalDate payrollMonth);

    List<Payroll> findByEmployeeIdOrderByPayrollMonthDesc(
            Long employeeId);

    long countByStatus(PayrollStatus status);

    @Query("SELECT COALESCE(SUM(p.monthlySalary), 0)FROM Payroll p")
    double getTotalMonthlySalary();
}