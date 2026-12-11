package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.DashboardResponseDTO;
import com.p1nova.erp.enums.AttendanceStatus;
import com.p1nova.erp.enums.LeaveStatus;
import com.p1nova.erp.enums.PayrollStatus;
import com.p1nova.erp.repository.AttendanceRepository;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.LeaveRepository;
import com.p1nova.erp.repository.PayrollRepository;
import com.p1nova.erp.service.DashboardService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private PayrollRepository payrollRepository;

    @Override
    public DashboardResponseDTO getDashboard() {

        LocalDate today = LocalDate.now();

        long totalEmployees =
                employeeRepository.count();

        long presentToday =
                attendanceRepository.countByAttendanceDateAndStatus(
                        today,
                        AttendanceStatus.PRESENT
                );

        long absentToday =
                attendanceRepository.countByAttendanceDateAndStatus(
                        today,
                        AttendanceStatus.ABSENT
                );

        long pendingLeaves =
                leaveRepository.countByStatus(LeaveStatus.PENDING);

        long approvedLeaves =
                leaveRepository.countByStatus(LeaveStatus.APPROVED);

        long rejectedLeaves =
                leaveRepository.countByStatus(LeaveStatus.REJECTED);

        long totalPayrolls =
                payrollRepository.count();

        long paidPayrolls =
                payrollRepository.countByStatus(PayrollStatus.PAID);

        long generatedPayrolls =
                payrollRepository.countByStatus(PayrollStatus.GENERATED);

        double totalMonthlySalary =
                payrollRepository.getTotalMonthlySalary();

        return DashboardResponseDTO.builder()
                .totalEmployees(totalEmployees)
                .presentToday(presentToday)
                .absentToday(absentToday)
                .pendingLeaves(pendingLeaves)
                .approvedLeaves(approvedLeaves)
                .rejectedLeaves(rejectedLeaves)
                .totalPayrolls(totalPayrolls)
                .paidPayrolls(paidPayrolls)
                .generatedPayrolls(generatedPayrolls)
                .totalMonthlySalary(totalMonthlySalary)
                .build();
    }
}