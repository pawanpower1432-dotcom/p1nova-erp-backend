package com.p1nova.erp.service;

import org.springframework.core.io.ByteArrayResource;

public interface ReportDownloadService {

    ByteArrayResource generateEmployeePdf();

    ByteArrayResource generateAttendancePdf();

    ByteArrayResource generateLeavePdf();

    ByteArrayResource generatePayrollPdf();

    ByteArrayResource generateEmployeeExcel();

    ByteArrayResource generateAttendanceExcel();

    ByteArrayResource generateLeaveExcel();

    ByteArrayResource generatePayrollExcel();
}