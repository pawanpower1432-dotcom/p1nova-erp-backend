package com.p1nova.erp.controller;

import com.p1nova.erp.service.ReportDownloadService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/reports/download")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
public class ReportDownloadController {


    private final ReportDownloadService reportDownloadService;


    public ReportDownloadController(
            ReportDownloadService reportDownloadService) {

        this.reportDownloadService =
                reportDownloadService;
    }


    // =========================================================
    // EMPLOYEE PDF
    // =========================================================

    @GetMapping("/employees/pdf")
    public ResponseEntity<ByteArrayResource>
    downloadEmployeePdf() {

        ByteArrayResource resource =
                reportDownloadService
                        .generateEmployeePdf();

        return pdfResponse(
                resource,
                "employee-report.pdf"
        );
    }


    // =========================================================
    // ATTENDANCE PDF
    // =========================================================

    @GetMapping("/attendance/pdf")
    public ResponseEntity<ByteArrayResource>
    downloadAttendancePdf() {

        ByteArrayResource resource =
                reportDownloadService
                        .generateAttendancePdf();

        return pdfResponse(
                resource,
                "attendance-report.pdf"
        );
    }


    // =========================================================
    // LEAVE PDF
    // =========================================================

    @GetMapping("/leaves/pdf")
    public ResponseEntity<ByteArrayResource>
    downloadLeavePdf() {

        ByteArrayResource resource =
                reportDownloadService
                        .generateLeavePdf();

        return pdfResponse(
                resource,
                "leave-report.pdf"
        );
    }


    // =========================================================
    // PAYROLL PDF
    // =========================================================

    @GetMapping("/payroll/pdf")
    public ResponseEntity<ByteArrayResource>
    downloadPayrollPdf() {

        ByteArrayResource resource =
                reportDownloadService
                        .generatePayrollPdf();

        return pdfResponse(
                resource,
                "payroll-report.pdf"
        );
    }


    // =========================================================
    // EMPLOYEE EXCEL
    // =========================================================

    @GetMapping("/employees/excel")
    public ResponseEntity<ByteArrayResource>
    downloadEmployeeExcel() {

        ByteArrayResource resource =
                reportDownloadService
                        .generateEmployeeExcel();

        return excelResponse(
                resource,
                "employee-report.xlsx"
        );
    }


    // =========================================================
    // ATTENDANCE EXCEL
    // =========================================================

    @GetMapping("/attendance/excel")
    public ResponseEntity<ByteArrayResource>
    downloadAttendanceExcel() {

        ByteArrayResource resource =
                reportDownloadService
                        .generateAttendanceExcel();

        return excelResponse(
                resource,
                "attendance-report.xlsx"
        );
    }


    // =========================================================
    // LEAVE EXCEL
    // =========================================================

    @GetMapping("/leaves/excel")
    public ResponseEntity<ByteArrayResource>
    downloadLeaveExcel() {

        ByteArrayResource resource =
                reportDownloadService
                        .generateLeaveExcel();

        return excelResponse(
                resource,
                "leave-report.xlsx"
        );
    }


    // =========================================================
    // PAYROLL EXCEL
    // =========================================================

    @GetMapping("/payroll/excel")
    public ResponseEntity<ByteArrayResource>
    downloadPayrollExcel() {

        ByteArrayResource resource =
                reportDownloadService
                        .generatePayrollExcel();

        return excelResponse(
                resource,
                "payroll-report.xlsx"
        );
    }


    // =========================================================
    // PDF RESPONSE
    // =========================================================

    private ResponseEntity<ByteArrayResource>
    pdfResponse(
            ByteArrayResource resource,
            String fileName) {

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.APPLICATION_PDF
        );

        headers.setContentDisposition(
                ContentDisposition
                        .attachment()
                        .filename(fileName)
                        .build()
        );

        headers.setContentLength(
                resource.contentLength()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }


    // =========================================================
    // EXCEL RESPONSE
    // =========================================================

    private ResponseEntity<ByteArrayResource>
    excelResponse(
            ByteArrayResource resource,
            String fileName) {

        HttpHeaders headers =
                new HttpHeaders();

        headers.setContentType(
                MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
        );

        headers.setContentDisposition(
                ContentDisposition
                        .attachment()
                        .filename(fileName)
                        .build()
        );

        headers.setContentLength(
                resource.contentLength()
        );

        return ResponseEntity.ok()
                .headers(headers)
                .body(resource);
    }
}