package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.PayrollRequestDTO;
import com.p1nova.erp.dto.PayrollResponseDTO;
import com.p1nova.erp.entity.*;
import com.p1nova.erp.enums.*;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.*;
import com.p1nova.erp.service.AuditLogService;
import com.p1nova.erp.service.NotificationService;
import com.p1nova.erp.service.PayrollService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PayrollServiceImpl
        implements PayrollService {

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private PayrollRepository payrollRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private SalaryHistoryRepository salaryHistoryRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private WeeklyOffScheduleRepository weeklyOffScheduleRepository;

    @Autowired
    private HolidayRepository holidayRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public PayrollResponseDTO generatePayroll(
            PayrollRequestDTO request) {

        Employee employee =
                employeeRepository.findById(request.getEmployeeId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"));

        LocalDate payrollMonth =
                request.getPayrollMonth()
                        .withDayOfMonth(1);

        LocalDate monthEnd =
                payrollMonth.withDayOfMonth(
                        payrollMonth.lengthOfMonth());

        if (payrollRepository
                .findByEmployeeIdAndPayrollMonth(
                        employee.getId(),
                        payrollMonth)
                .isPresent()) {

            throw new BadRequestException(
                    "Payroll already generated for this employee and month");
        }

        SalaryHistory salaryHistory =
                salaryHistoryRepository
                        .findFirstByEmployeeIdAndEffectiveFromLessThanEqualOrderByEffectiveFromDesc(
                                employee.getId(),
                                payrollMonth)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Salary history not found for this month"));

        double monthlySalary =
                salaryHistory.getMonthlySalary();

        /*
         * Get attendance for payroll month
         */
        List<Attendance> attendanceList =
                attendanceRepository
                        .findByEmployeeIdAndAttendanceDateBetween(
                                employee.getId(),
                                payrollMonth,
                                monthEnd);

        /*
         * Get holidays for payroll month
         */
        List<Holiday> holidays =
                holidayRepository.findByDateBetween(
                        payrollMonth,
                        monthEnd);

        /*
         * Get weekly-off schedules for payroll month
         */
        List<WeeklyOffSchedule> weeklyOffSchedules =
                weeklyOffScheduleRepository
                        .findByEmployeeIdAndWeekStartDateBetween(
                                employee.getId(),
                                payrollMonth,
                                monthEnd);

        /*
         * Build weekly-off dates
         */
        java.util.Set<LocalDate> weeklyOffDates =
                new java.util.HashSet<>();

        for (WeeklyOffSchedule schedule : weeklyOffSchedules) {

            LocalDate weekStart =
                    schedule.getWeekStartDate();

            WeekOffDay weekOffDay =
                    schedule.getWeekOffDay();

            LocalDate weekOffDate;

            if (weekOffDay == WeekOffDay.SATURDAY) {
                weekOffDate =
                        weekStart.plusDays(5);
            } else {
                weekOffDate =
                        weekStart.plusDays(6);
            }

            if (!weekOffDate.isBefore(payrollMonth)
                    && !weekOffDate.isAfter(monthEnd)) {

                weeklyOffDates.add(weekOffDate);
            }
        }

        /*
         * Holiday dates
         */
        java.util.Set<LocalDate> holidayDates =
                holidays.stream()
                        .map(Holiday::getDate)
                        .collect(java.util.stream.Collectors.toSet());

        /*
         * Calculate actual working days
         */
        int workingDays = 0;

        LocalDate currentDate = payrollMonth;

        while (!currentDate.isAfter(monthEnd)) {

            if (!weeklyOffDates.contains(currentDate)
                    && !holidayDates.contains(currentDate)) {

                workingDays++;
            }

            currentDate =
                    currentDate.plusDays(1);
        }

        if (workingDays <= 0) {
            throw new BadRequestException(
                    "No working days found for this payroll month");
        }

        /*
         * Attendance calculation
         */
        double paidDays = 0.0;

        for (Attendance attendance : attendanceList) {

            LocalDate date =
                    attendance.getAttendanceDate();

            if (weeklyOffDates.contains(date)
                    || holidayDates.contains(date)) {
                continue;
            }

            if (attendance.getStatus()
                    == AttendanceStatus.PRESENT) {

                paidDays += 1.0;

            } else if (attendance.getStatus()
                    == AttendanceStatus.HALF_DAY) {

                paidDays += 0.5;
            }
        }

        /*
         * Approved leave calculation
         */
        List<Leave> approvedLeaves =
                leaveRepository
                        .findByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                                employee.getId(),
                                LeaveStatus.APPROVED,
                                monthEnd,
                                payrollMonth);

        double unpaidLeaveDays = 0.0;

        for (Leave leave : approvedLeaves) {

            LocalDate start =
                    leave.getStartDate()
                            .isBefore(payrollMonth)
                            ? payrollMonth
                            : leave.getStartDate();

            LocalDate end =
                    leave.getEndDate()
                            .isAfter(monthEnd)
                            ? monthEnd
                            : leave.getEndDate();

            LocalDate date = start;

            while (!date.isAfter(end)) {

                if (!weeklyOffDates.contains(date)
                        && !holidayDates.contains(date)) {

                    if (leave.getLeaveType()
                            == LeaveType.UNPAID) {

                        unpaidLeaveDays += 1.0;

                    } else {

                        paidDays += 1.0;
                    }
                }

                date = date.plusDays(1);
            }
        }

        /*
         * Manual unpaid days from request
         */
        int requestedUnpaidDays =
                request.getUnpaidDays() == null
                        ? 0
                        : request.getUnpaidDays();

        double totalUnpaidDays =
                requestedUnpaidDays + unpaidLeaveDays;

        if (totalUnpaidDays > workingDays) {
            throw new BadRequestException(
                    "Unpaid days cannot exceed working days");
        }

        /*
         * Absent days automatically become unpaid
         */
        double calculatedUnpaidDays =
                workingDays - paidDays;

        if (calculatedUnpaidDays < 0) {
            calculatedUnpaidDays = 0;
        }

        totalUnpaidDays =
                Math.max(
                        totalUnpaidDays,
                        calculatedUnpaidDays);

        if (totalUnpaidDays > workingDays) {
            totalUnpaidDays = workingDays;
        }

        /*
         * Salary calculation
         */
        double perDaySalary =
                monthlySalary / workingDays;

        double deductions =
                perDaySalary * totalUnpaidDays;

        double netSalary =
                monthlySalary - deductions;

        double roundedPerDaySalary =
                Math.round(perDaySalary * 100.0) / 100.0;

        double roundedDeductions =
                Math.round(deductions * 100.0) / 100.0;

        double roundedNetSalary =
                Math.round(netSalary * 100.0) / 100.0;

        int finalUnpaidDays =
                (int) Math.ceil(totalUnpaidDays);

        int finalPaidDays =
                workingDays - finalUnpaidDays;

        Payroll payroll = new Payroll();

        payroll.setEmployee(employee);
        payroll.setPayrollMonth(payrollMonth);
        payroll.setMonthlySalary(monthlySalary);
        payroll.setWorkingDays(workingDays);
        payroll.setPaidDays(finalPaidDays);
        payroll.setUnpaidDays(finalUnpaidDays);
        payroll.setPerDaySalary(roundedPerDaySalary);
        payroll.setDeductions(roundedDeductions);
        payroll.setNetSalary(roundedNetSalary);
        payroll.setStatus(PayrollStatus.GENERATED);

        Payroll saved =
                payrollRepository.save(payroll);

        auditLogService.createAuditLog(
                "SYSTEM",
                "GENERATE",
                "PAYROLL",
                "Payroll",
                saved.getId(),
                "Payroll generated for employee: "
                        + saved.getEmployee().getName()
        );

        return convertToResponse(saved);
    }

    @Override
    public List<PayrollResponseDTO> getAllPayroll() {

        return payrollRepository.findAll()
                .stream()
                .sorted((p1, p2) ->
                        p2.getPayrollMonth()
                                .compareTo(p1.getPayrollMonth()))
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public PayrollResponseDTO getPayrollById(Long id) {

        Payroll payroll =
                payrollRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Payroll not found"));

        return convertToResponse(payroll);
    }

    @Override
    public List<PayrollResponseDTO>
    getEmployeePayroll(Long employeeId) {

        User user = getCurrentUser();

        if (user.getRole() == Role.EMPLOYEE
                || user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null
                    || !user.getEmployee()
                    .getId()
                    .equals(employeeId)) {

                throw new AccessDeniedException(
                        "You can access only your own payroll");
            }

        } else if (user.getRole() != Role.CEO
                && user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Access denied");
        }

        employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found"));

        return payrollRepository
                .findByEmployeeIdOrderByPayrollMonthDesc(
                        employeeId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public PayrollResponseDTO markAsPaid(Long id) {

        Payroll payroll =
                payrollRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Payroll not found"));

        if (payroll.getStatus() != PayrollStatus.GENERATED) {
            throw new BadRequestException(
                    "Only generated payroll can be marked as paid");
        }

        payroll.setStatus(PayrollStatus.PAID);

        Payroll saved =
                payrollRepository.save(payroll);

        auditLogService.createAuditLog(
                "SYSTEM",
                "PAID",
                "PAYROLL",
                "Payroll",
                saved.getId(),
                "Payroll marked as paid for employee: "
                        + saved.getEmployee().getName()
        );

        notificationService.createNotification(
                saved.getEmployee().getId(),
                "Payroll Paid",
                "Your payroll has been marked as paid."
        );

        return convertToResponse(saved);
    }

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication required");
        }

        return userRepository
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));
    }

    private PayrollResponseDTO convertToResponse(
            Payroll payroll) {

        return new PayrollResponseDTO(
                payroll.getId(),
                payroll.getEmployee().getId(),
                payroll.getEmployee().getName(),
                payroll.getPayrollMonth(),
                payroll.getMonthlySalary(),
                payroll.getWorkingDays(),
                payroll.getPaidDays(),
                payroll.getUnpaidDays(),
                payroll.getPerDaySalary(),
                payroll.getDeductions(),
                payroll.getNetSalary(),
                payroll.getStatus()
        );
    }
}