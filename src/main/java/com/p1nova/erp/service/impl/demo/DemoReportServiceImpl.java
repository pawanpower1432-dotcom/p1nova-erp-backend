package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoReportResponseDTO;
import com.p1nova.erp.dto.demo.DemoEmployeeReportDTO;
import com.p1nova.erp.dto.demo.DemoAttendanceReportDTO;
import com.p1nova.erp.dto.demo.DemoLeaveReportDTO;
import com.p1nova.erp.dto.demo.DemoPayrollReportDTO;

import com.p1nova.erp.enums.EmployeeStatus;
import com.p1nova.erp.enums.AttendanceStatus;
import com.p1nova.erp.enums.LeaveType;
import com.p1nova.erp.enums.LeaveStatus;
import com.p1nova.erp.enums.PayrollStatus;

import com.p1nova.erp.service.demo.DemoReportService;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DemoReportServiceImpl implements DemoReportService {

    private final List<DemoEmployeeReportDTO> employees =
            List.of(

                    DemoEmployeeReportDTO.builder()
                            .id(101L)
                            .name("Rahul Sharma")
                            .email("rahul@example.com")
                            .phone("9876543210")
                            .departmentId(1L)
                            .departmentName("Engineering")
                            .designation("Java Developer")
                            .salary(35000.0)
                            .status(EmployeeStatus.ACTIVE)
                            .build(),

                    DemoEmployeeReportDTO.builder()
                            .id(102L)
                            .name("Priya Reddy")
                            .email("priya@example.com")
                            .phone("9876543211")
                            .departmentId(2L)
                            .departmentName("Human Resources")
                            .designation("HR Executive")
                            .salary(40000.0)
                            .status(EmployeeStatus.ACTIVE)
                            .build(),

                    DemoEmployeeReportDTO.builder()
                            .id(103L)
                            .name("Arjun Kumar")
                            .email("arjun@example.com")
                            .phone("9876543212")
                            .departmentId(1L)
                            .departmentName("Engineering")
                            .designation("Backend Developer")
                            .salary(30000.0)
                            .status(EmployeeStatus.ACTIVE)
                            .build(),

                    DemoEmployeeReportDTO.builder()
                            .id(104L)
                            .name("Sneha Rao")
                            .email("sneha@example.com")
                            .phone("9876543213")
                            .departmentId(3L)
                            .departmentName("Finance")
                            .designation("Accountant")
                            .salary(45000.0)
                            .status(EmployeeStatus.ACTIVE)
                            .build(),

                    DemoEmployeeReportDTO.builder()
                            .id(105L)
                            .name("Vikram Singh")
                            .email("vikram@example.com")
                            .phone("9876543214")
                            .departmentId(1L)
                            .departmentName("Engineering")
                            .designation("Software Engineer")
                            .salary(35000.0)
                            .status(EmployeeStatus.INACTIVE)
                            .build()
            );

    private final List<DemoAttendanceReportDTO> attendanceRecords =
            List.of(

                    DemoAttendanceReportDTO.builder()
                            .id(1L)
                            .employeeId(101L)
                            .employeeName("Rahul Sharma")
                            .attendanceDate(LocalDate.of(2026, 12, 1))
                            .checkIn(LocalDateTime.of(2026, 12, 1, 9, 0))
                            .checkOut(LocalDateTime.of(2026, 12, 1, 18, 0))
                            .workingHours(9.0)
                            .status(AttendanceStatus.PRESENT)
                            .build(),

                    DemoAttendanceReportDTO.builder()
                            .id(2L)
                            .employeeId(102L)
                            .employeeName("Priya Reddy")
                            .attendanceDate(LocalDate.of(2026, 12, 1))
                            .checkIn(LocalDateTime.of(2026, 12, 1, 9, 15))
                            .checkOut(LocalDateTime.of(2026, 12, 1, 17, 15))
                            .workingHours(8.0)
                            .status(AttendanceStatus.PRESENT)
                            .build(),

                    DemoAttendanceReportDTO.builder()
                            .id(3L)
                            .employeeId(103L)
                            .employeeName("Arjun Kumar")
                            .attendanceDate(LocalDate.of(2026, 12, 1))
                            .checkIn(LocalDateTime.of(2026, 12, 1, 9, 30))
                            .checkOut(LocalDateTime.of(2026, 12, 1, 13, 30))
                            .workingHours(4.0)
                            .status(AttendanceStatus.HALF_DAY)
                            .build(),

                    DemoAttendanceReportDTO.builder()
                            .id(4L)
                            .employeeId(104L)
                            .employeeName("Sneha Rao")
                            .attendanceDate(LocalDate.of(2026, 12, 1))
                            .checkIn(null)
                            .checkOut(null)
                            .workingHours(0.0)
                            .status(AttendanceStatus.ABSENT)
                            .build(),

                    DemoAttendanceReportDTO.builder()
                            .id(5L)
                            .employeeId(105L)
                            .employeeName("Vikram Singh")
                            .attendanceDate(LocalDate.of(2026, 12, 1))
                            .checkIn(null)
                            .checkOut(null)
                            .workingHours(0.0)
                            .status(AttendanceStatus.WEEK_OFF)
                            .build(),

                    DemoAttendanceReportDTO.builder()
                            .id(6L)
                            .employeeId(101L)
                            .employeeName("Rahul Sharma")
                            .attendanceDate(LocalDate.of(2026, 12, 2))
                            .checkIn(LocalDateTime.of(2026, 12, 2, 9, 5))
                            .checkOut(LocalDateTime.of(2026, 12, 2, 18, 5))
                            .workingHours(9.0)
                            .status(AttendanceStatus.PRESENT)
                            .build(),

                    DemoAttendanceReportDTO.builder()
                            .id(7L)
                            .employeeId(102L)
                            .employeeName("Priya Reddy")
                            .attendanceDate(LocalDate.of(2026, 12, 2))
                            .checkIn(LocalDateTime.of(2026, 12, 2, 9, 0))
                            .checkOut(LocalDateTime.of(2026, 12, 2, 18, 0))
                            .workingHours(9.0)
                            .status(AttendanceStatus.PRESENT)
                            .build(),

                    DemoAttendanceReportDTO.builder()
                            .id(8L)
                            .employeeId(103L)
                            .employeeName("Arjun Kumar")
                            .attendanceDate(LocalDate.of(2026, 12, 2))
                            .checkIn(LocalDateTime.of(2026, 12, 2, 9, 0))
                            .checkOut(LocalDateTime.of(2026, 12, 2, 18, 0))
                            .workingHours(9.0)
                            .status(AttendanceStatus.PRESENT)
                            .build(),

                    DemoAttendanceReportDTO.builder()
                            .id(9L)
                            .employeeId(104L)
                            .employeeName("Sneha Rao")
                            .attendanceDate(LocalDate.of(2026, 12, 2))
                            .checkIn(LocalDateTime.of(2026, 12, 2, 9, 0))
                            .checkOut(LocalDateTime.of(2026, 12, 2, 18, 0))
                            .workingHours(9.0)
                            .status(AttendanceStatus.PRESENT)
                            .build(),

                    DemoAttendanceReportDTO.builder()
                            .id(10L)
                            .employeeId(105L)
                            .employeeName("Vikram Singh")
                            .attendanceDate(LocalDate.of(2026, 12, 2))
                            .checkIn(null)
                            .checkOut(null)
                            .workingHours(0.0)
                            .status(AttendanceStatus.ABSENT)
                            .build()
            );

    private final List<DemoLeaveReportDTO> leaves =
            List.of(

                    DemoLeaveReportDTO.builder()
                            .id(1L)
                            .employeeId(101L)
                            .employeeName("Rahul Sharma")
                            .leaveType(LeaveType.CASUAL)
                            .startDate(LocalDate.of(2026, 12, 5))
                            .endDate(LocalDate.of(2026, 12, 6))
                            .reason("Personal work")
                            .status(LeaveStatus.APPROVED)
                            .appliedAt(LocalDateTime.of(2026, 12, 2, 10, 0))
                            .build(),

                    DemoLeaveReportDTO.builder()
                            .id(2L)
                            .employeeId(102L)
                            .employeeName("Priya Reddy")
                            .leaveType(LeaveType.SICK)
                            .startDate(LocalDate.of(2026, 12, 8))
                            .endDate(LocalDate.of(2026, 12, 8))
                            .reason("Health reasons")
                            .status(LeaveStatus.PENDING)
                            .appliedAt(LocalDateTime.of(2026, 12, 3, 11, 0))
                            .build(),

                    DemoLeaveReportDTO.builder()
                            .id(3L)
                            .employeeId(103L)
                            .employeeName("Arjun Kumar")
                            .leaveType(LeaveType.EARNED)
                            .startDate(LocalDate.of(2026, 12, 10))
                            .endDate(LocalDate.of(2026, 12, 11))
                            .reason("Family function")
                            .status(LeaveStatus.APPROVED)
                            .appliedAt(LocalDateTime.of(2026, 12, 4, 9, 30))
                            .build(),

                    DemoLeaveReportDTO.builder()
                            .id(4L)
                            .employeeId(104L)
                            .employeeName("Sneha Rao")
                            .leaveType(LeaveType.UNPAID)
                            .startDate(LocalDate.of(2026, 12, 15))
                            .endDate(LocalDate.of(2026, 12, 15))
                            .reason("Personal commitment")
                            .status(LeaveStatus.REJECTED)
                            .appliedAt(LocalDateTime.of(2026, 12, 5, 14, 0))
                            .build(),

                    DemoLeaveReportDTO.builder()
                            .id(5L)
                            .employeeId(105L)
                            .employeeName("Vikram Singh")
                            .leaveType(LeaveType.CASUAL)
                            .startDate(LocalDate.of(2026, 12, 18))
                            .endDate(LocalDate.of(2026, 12, 19))
                            .reason("Personal work")
                            .status(LeaveStatus.PENDING)
                            .appliedAt(LocalDateTime.of(2026, 12, 6, 10, 30))
                            .build()
            );

    private final List<DemoPayrollReportDTO> payrolls =
            List.of(

                    DemoPayrollReportDTO.builder()
                            .id(1L)
                            .employeeId(101L)
                            .employeeName("Rahul Sharma")
                            .payrollMonth(LocalDate.of(2026, 12, 1))
                            .monthlySalary(35000.0)
                            .workingDays(26)
                            .paidDays(26)
                            .unpaidDays(0)
                            .perDaySalary(1346.15)
                            .deductions(1000.0)
                            .netSalary(34000.0)
                            .status(PayrollStatus.PAID)
                            .build(),

                    DemoPayrollReportDTO.builder()
                            .id(2L)
                            .employeeId(102L)
                            .employeeName("Priya Reddy")
                            .payrollMonth(LocalDate.of(2026, 12, 1))
                            .monthlySalary(40000.0)
                            .workingDays(26)
                            .paidDays(26)
                            .unpaidDays(0)
                            .perDaySalary(1538.46)
                            .deductions(1500.0)
                            .netSalary(38500.0)
                            .status(PayrollStatus.PAID)
                            .build(),

                    DemoPayrollReportDTO.builder()
                            .id(3L)
                            .employeeId(103L)
                            .employeeName("Arjun Kumar")
                            .payrollMonth(LocalDate.of(2026, 12, 1))
                            .monthlySalary(30000.0)
                            .workingDays(26)
                            .paidDays(24)
                            .unpaidDays(2)
                            .perDaySalary(1153.85)
                            .deductions(2307.70)
                            .netSalary(27692.30)
                            .status(PayrollStatus.GENERATED)
                            .build(),

                    DemoPayrollReportDTO.builder()
                            .id(4L)
                            .employeeId(104L)
                            .employeeName("Sneha Rao")
                            .payrollMonth(LocalDate.of(2026, 12, 1))
                            .monthlySalary(45000.0)
                            .workingDays(26)
                            .paidDays(26)
                            .unpaidDays(0)
                            .perDaySalary(1730.77)
                            .deductions(2000.0)
                            .netSalary(43000.0)
                            .status(PayrollStatus.PAID)
                            .build(),

                    DemoPayrollReportDTO.builder()
                            .id(5L)
                            .employeeId(105L)
                            .employeeName("Vikram Singh")
                            .payrollMonth(LocalDate.of(2026, 12, 1))
                            .monthlySalary(35000.0)
                            .workingDays(26)
                            .paidDays(20)
                            .unpaidDays(6)
                            .perDaySalary(1346.15)
                            .deductions(8076.90)
                            .netSalary(26923.10)
                            .status(PayrollStatus.GENERATED)
                            .build()
            );

    @Override
    public DemoReportResponseDTO getDemoReport() {

        return DemoReportResponseDTO.builder()
                .totalEmployees(employees.size())
                .totalAttendanceRecords(attendanceRecords.size())
                .totalLeaves(leaves.size())
                .totalPayrolls(payrolls.size())
                .paidPayrolls(payrolls.stream()
                        .filter(p -> p.getStatus() == PayrollStatus.PAID)
                        .count())
                .generatedPayrolls(payrolls.stream()
                        .filter(p -> p.getStatus() == PayrollStatus.GENERATED)
                        .count())
                .totalMonthlySalary(employees.stream()
                        .mapToDouble(DemoEmployeeReportDTO::getSalary)
                        .sum())
                .build();
    }

    @Override
    public List<DemoEmployeeReportDTO> getDemoEmployeeReport() {
        return employees;
    }

    @Override
    public List<DemoAttendanceReportDTO> getDemoAttendanceReport() {
        return attendanceRecords;
    }

    @Override
    public List<DemoLeaveReportDTO> getDemoLeaveReport() {
        return leaves;
    }

    @Override
    public List<DemoPayrollReportDTO> getDemoPayrollReport() {
        return payrolls;
    }
}