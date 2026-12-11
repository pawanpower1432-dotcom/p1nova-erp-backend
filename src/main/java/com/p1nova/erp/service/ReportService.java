package com.p1nova.erp.service;

import com.p1nova.erp.dto.AttendanceReportDTO;
import com.p1nova.erp.dto.EmployeeReportDTO;
import com.p1nova.erp.dto.LeaveReportDTO;
import com.p1nova.erp.dto.PayrollReportDTO;
import com.p1nova.erp.dto.ReportResponseDTO;

import java.util.List;

public interface ReportService {

    ReportResponseDTO getReport();

    List<EmployeeReportDTO> getEmployeeReport();

    List<AttendanceReportDTO> getAttendanceReport();

    List<LeaveReportDTO> getLeaveReport();

    List<PayrollReportDTO> getPayrollReport();
}