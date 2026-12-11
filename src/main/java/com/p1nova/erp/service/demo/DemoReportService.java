package com.p1nova.erp.service.demo;

import com.p1nova.erp.dto.demo.DemoReportResponseDTO;
import com.p1nova.erp.dto.demo.DemoEmployeeReportDTO;
import com.p1nova.erp.dto.demo.DemoAttendanceReportDTO;
import com.p1nova.erp.dto.demo.DemoLeaveReportDTO;
import com.p1nova.erp.dto.demo.DemoPayrollReportDTO;

import java.util.List;

public interface DemoReportService {

    DemoReportResponseDTO getDemoReport();

    List<DemoEmployeeReportDTO> getDemoEmployeeReport();

    List<DemoAttendanceReportDTO> getDemoAttendanceReport();

    List<DemoLeaveReportDTO> getDemoLeaveReport();

    List<DemoPayrollReportDTO> getDemoPayrollReport();
}