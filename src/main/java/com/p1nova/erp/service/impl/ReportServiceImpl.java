package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.AttendanceReportDTO;
import com.p1nova.erp.dto.EmployeeReportDTO;
import com.p1nova.erp.dto.LeaveReportDTO;
import com.p1nova.erp.dto.PayrollReportDTO;
import com.p1nova.erp.dto.ReportResponseDTO;
import com.p1nova.erp.entity.Attendance;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.Leave;
import com.p1nova.erp.entity.Payroll;
import com.p1nova.erp.enums.PayrollStatus;
import com.p1nova.erp.repository.AttendanceRepository;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.LeaveRepository;
import com.p1nova.erp.repository.PayrollRepository;
import com.p1nova.erp.service.ReportService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReportServiceImpl implements ReportService {

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRepository leaveRepository;
    private final PayrollRepository payrollRepository;

    public ReportServiceImpl(
            EmployeeRepository employeeRepository,
            AttendanceRepository attendanceRepository,
            LeaveRepository leaveRepository,
            PayrollRepository payrollRepository) {

        this.employeeRepository = employeeRepository;
        this.attendanceRepository = attendanceRepository;
        this.leaveRepository = leaveRepository;
        this.payrollRepository = payrollRepository;
    }


    @Override
    public ReportResponseDTO getReport() {

        long totalEmployees =
                employeeRepository.count();

        long totalAttendanceRecords =
                attendanceRepository.count();

        long totalLeaves =
                leaveRepository.count();

        long totalPayrolls =
                payrollRepository.count();

        long paidPayrolls =
                payrollRepository.countByStatus(
                        PayrollStatus.PAID
                );

        long generatedPayrolls =
                payrollRepository.countByStatus(
                        PayrollStatus.GENERATED
                );

        double totalMonthlySalary =
                payrollRepository.getTotalMonthlySalary();

        return ReportResponseDTO.builder()
                .totalEmployees(totalEmployees)
                .totalAttendanceRecords(
                        totalAttendanceRecords
                )
                .totalLeaves(totalLeaves)
                .totalPayrolls(totalPayrolls)
                .paidPayrolls(paidPayrolls)
                .generatedPayrolls(
                        generatedPayrolls
                )
                .totalMonthlySalary(
                        totalMonthlySalary
                )
                .build();
    }


    @Override
    public List<EmployeeReportDTO> getEmployeeReport() {

        return employeeRepository.findAll()
                .stream()
                .map(this::mapEmployee)
                .toList();
    }


    @Override
    public List<AttendanceReportDTO> getAttendanceReport() {

        return attendanceRepository.findAll()
                .stream()
                .map(this::mapAttendance)
                .toList();
    }


    @Override
    public List<LeaveReportDTO> getLeaveReport() {

        return leaveRepository.findAll()
                .stream()
                .map(this::mapLeave)
                .toList();
    }


    @Override
    public List<PayrollReportDTO> getPayrollReport() {

        return payrollRepository.findAll()
                .stream()
                .map(this::mapPayroll)
                .toList();
    }


    private EmployeeReportDTO mapEmployee(
            Employee employee) {

        Long departmentId = null;
        String departmentName = null;

        if (employee.getDepartment() != null) {

            departmentId =
                    employee.getDepartment().getId();

            departmentName =
                    employee.getDepartment()
                            .getDepartmentName();
        }

        return EmployeeReportDTO.builder()
                .id(employee.getId())
                .name(employee.getName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .departmentId(departmentId)
                .departmentName(departmentName)
                .designation(employee.getDesignation())
                .salary(employee.getSalary())
                .status(employee.getStatus())
                .build();
    }


    private AttendanceReportDTO mapAttendance(
            Attendance attendance) {

        Employee employee =
                attendance.getEmployee();

        return AttendanceReportDTO.builder()
                .id(attendance.getId())
                .employeeId(
                        employee != null
                                ? employee.getId()
                                : null
                )
                .employeeName(
                        employee != null
                                ? employee.getName()
                                : "Unknown Employee"
                )
                .attendanceDate(
                        attendance.getAttendanceDate()
                )
                .checkIn(
                        attendance.getCheckIn()
                )
                .checkOut(
                        attendance.getCheckOut()
                )
                .workingHours(
                        attendance.getWorkingHours()
                )
                .status(
                        attendance.getStatus()
                )
                .build();
    }


    private LeaveReportDTO mapLeave(
            Leave leave) {

        Employee employee =
                leave.getEmployee();

        return LeaveReportDTO.builder()
                .id(leave.getId())
                .employeeId(
                        employee != null
                                ? employee.getId()
                                : null
                )
                .employeeName(
                        employee != null
                                ? employee.getName()
                                : "Unknown Employee"
                )
                .leaveType(
                        leave.getLeaveType()
                )
                .startDate(
                        leave.getStartDate()
                )
                .endDate(
                        leave.getEndDate()
                )
                .reason(
                        leave.getReason()
                )
                .status(
                        leave.getStatus()
                )
                .appliedAt(
                        leave.getAppliedAt()
                )
                .build();
    }


    private PayrollReportDTO mapPayroll(
            Payroll payroll) {

        Employee employee =
                payroll.getEmployee();

        return PayrollReportDTO.builder()
                .id(payroll.getId())
                .employeeId(
                        employee != null
                                ? employee.getId()
                                : null
                )
                .employeeName(
                        employee != null
                                ? employee.getName()
                                : "Unknown Employee"
                )
                .payrollMonth(
                        payroll.getPayrollMonth()
                )
                .monthlySalary(
                        payroll.getMonthlySalary()
                )
                .workingDays(
                        payroll.getWorkingDays()
                )
                .paidDays(
                        payroll.getPaidDays()
                )
                .unpaidDays(
                        payroll.getUnpaidDays()
                )
                .perDaySalary(
                        payroll.getPerDaySalary()
                )
                .deductions(
                        payroll.getDeductions()
                )
                .netSalary(
                        payroll.getNetSalary()
                )
                .status(
                        payroll.getStatus()
                )
                .build();
    }
}