package com.p1nova.erp.service.impl;

import com.p1nova.erp.entity.Attendance;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.Leave;
import com.p1nova.erp.entity.Payroll;

import com.p1nova.erp.repository.AttendanceRepository;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.LeaveRepository;
import com.p1nova.erp.repository.PayrollRepository;

import com.p1nova.erp.service.ReportDownloadService;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;

import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportDownloadServiceImpl
        implements ReportDownloadService {

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRepository leaveRepository;
    private final PayrollRepository payrollRepository;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");


    public ReportDownloadServiceImpl(
            EmployeeRepository employeeRepository,
            AttendanceRepository attendanceRepository,
            LeaveRepository leaveRepository,
            PayrollRepository payrollRepository) {

        this.employeeRepository = employeeRepository;
        this.attendanceRepository = attendanceRepository;
        this.leaveRepository = leaveRepository;
        this.payrollRepository = payrollRepository;
    }


    // =========================================================
    // PDF DOWNLOADS
    // =========================================================

    @Override
    public ByteArrayResource generateEmployeePdf() {

        return createEmployeePdf(
                employeeRepository.findAll()
        );
    }


    @Override
    public ByteArrayResource generateAttendancePdf() {

        return createAttendancePdf(
                attendanceRepository.findAll()
        );
    }


    @Override
    public ByteArrayResource generateLeavePdf() {

        return createLeavePdf(
                leaveRepository.findAll()
        );
    }


    @Override
    public ByteArrayResource generatePayrollPdf() {

        return createPayrollPdf(
                payrollRepository.findAll()
        );
    }


    // =========================================================
    // EXCEL DOWNLOADS
    // =========================================================

    @Override
    public ByteArrayResource generateEmployeeExcel() {

        return createEmployeeExcel(
                employeeRepository.findAll()
        );
    }


    @Override
    public ByteArrayResource generateAttendanceExcel() {

        return createAttendanceExcel(
                attendanceRepository.findAll()
        );
    }


    @Override
    public ByteArrayResource generateLeaveExcel() {

        return createLeaveExcel(
                leaveRepository.findAll()
        );
    }


    @Override
    public ByteArrayResource generatePayrollExcel() {

        return createPayrollExcel(
                payrollRepository.findAll()
        );
    }


    // =========================================================
    // EMPLOYEE PDF
    // =========================================================

    private ByteArrayResource createEmployeePdf(
            List<Employee> employees) {

        try {

            ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

            Document document =
                    new Document();

            PdfWriter.getInstance(
                    document,
                    output
            );

            document.open();

            addPdfTitle(
                    document,
                    "Employee Report"
            );

            PdfPTable table =
                    new PdfPTable(6);

            table.setWidthPercentage(100);

            addHeader(
                    table,
                    "ID",
                    "Name",
                    "Email",
                    "Phone",
                    "Designation",
                    "Status"
            );

            for (Employee employee : employees) {

                table.addCell(
                        String.valueOf(
                                employee.getId()
                        )
                );

                table.addCell(
                        safe(employee.getName())
                );

                table.addCell(
                        safe(employee.getEmail())
                );

                table.addCell(
                        safe(employee.getPhone())
                );

                table.addCell(
                        safe(employee.getDesignation())
                );

                table.addCell(
                        employee.getStatus() != null
                                ? employee.getStatus().name()
                                : "-"
                );
            }

            document.add(table);

            document.close();

            return new ByteArrayResource(
                    output.toByteArray()
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate employee PDF",
                    e
            );
        }
    }


    // =========================================================
    // ATTENDANCE PDF
    // =========================================================

    private ByteArrayResource createAttendancePdf(
            List<Attendance> attendance) {

        try {

            ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

            Document document =
                    new Document();

            PdfWriter.getInstance(
                    document,
                    output
            );

            document.open();

            addPdfTitle(
                    document,
                    "Attendance Report"
            );

            PdfPTable table =
                    new PdfPTable(6);

            table.setWidthPercentage(100);

            addHeader(
                    table,
                    "Employee",
                    "Date",
                    "Check In",
                    "Check Out",
                    "Working Hours",
                    "Status"
            );

            for (Attendance item : attendance) {

                Employee employee =
                        item.getEmployee();

                table.addCell(
                        employee != null
                                ? safe(employee.getName())
                                : "-"
                );

                table.addCell(
                        item.getAttendanceDate() != null
                                ? item.getAttendanceDate()
                                .format(DATE_FORMAT)
                                : "-"
                );

                table.addCell(
                        item.getCheckIn() != null
                                ? item.getCheckIn()
                                .format(DATE_TIME_FORMAT)
                                : "-"
                );

                table.addCell(
                        item.getCheckOut() != null
                                ? item.getCheckOut()
                                .format(DATE_TIME_FORMAT)
                                : "-"
                );

                table.addCell(
                        item.getWorkingHours() != null
                                ? String.valueOf(
                                item.getWorkingHours()
                        )
                                : "-"
                );

                table.addCell(
                        item.getStatus() != null
                                ? item.getStatus().name()
                                : "-"
                );
            }

            document.add(table);

            document.close();

            return new ByteArrayResource(
                    output.toByteArray()
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate attendance PDF",
                    e
            );
        }
    }


    // =========================================================
    // LEAVE PDF
    // =========================================================

    private ByteArrayResource createLeavePdf(
            List<Leave> leaves) {

        try {

            ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

            Document document =
                    new Document();

            PdfWriter.getInstance(
                    document,
                    output
            );

            document.open();

            addPdfTitle(
                    document,
                    "Leave Report"
            );

            PdfPTable table =
                    new PdfPTable(7);

            table.setWidthPercentage(100);

            addHeader(
                    table,
                    "Employee",
                    "Leave Type",
                    "Start Date",
                    "End Date",
                    "Reason",
                    "Status",
                    "Applied At"
            );

            for (Leave leave : leaves) {

                Employee employee =
                        leave.getEmployee();

                table.addCell(
                        employee != null
                                ? safe(employee.getName())
                                : "-"
                );

                table.addCell(
                        leave.getLeaveType() != null
                                ? leave.getLeaveType().name()
                                : "-"
                );

                table.addCell(
                        leave.getStartDate() != null
                                ? leave.getStartDate()
                                .format(DATE_FORMAT)
                                : "-"
                );

                table.addCell(
                        leave.getEndDate() != null
                                ? leave.getEndDate()
                                .format(DATE_FORMAT)
                                : "-"
                );

                table.addCell(
                        safe(leave.getReason())
                );

                table.addCell(
                        leave.getStatus() != null
                                ? leave.getStatus().name()
                                : "-"
                );

                table.addCell(
                        leave.getAppliedAt() != null
                                ? leave.getAppliedAt()
                                .format(DATE_TIME_FORMAT)
                                : "-"
                );
            }

            document.add(table);

            document.close();

            return new ByteArrayResource(
                    output.toByteArray()
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate leave PDF",
                    e
            );
        }
    }
    // =========================================================
    // PAYROLL PDF
    // =========================================================

    private ByteArrayResource createPayrollPdf(
            List<Payroll> payrolls) {

        try {

            ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

            Document document =
                    new Document();

            PdfWriter.getInstance(
                    document,
                    output
            );

            document.open();

            addPdfTitle(
                    document,
                    "Payroll Report"
            );

            PdfPTable table =
                    new PdfPTable(8);

            table.setWidthPercentage(100);

            addHeader(
                    table,
                    "Employee",
                    "Payroll Month",
                    "Monthly Salary",
                    "Working Days",
                    "Paid Days",
                    "Unpaid Days",
                    "Deductions",
                    "Net Salary"
            );

            for (Payroll payroll : payrolls) {

                Employee employee =
                        payroll.getEmployee();

                table.addCell(
                        employee != null
                                ? safe(employee.getName())
                                : "-"
                );

                table.addCell(
                        payroll.getPayrollMonth() != null
                                ? payroll.getPayrollMonth()
                                .format(DATE_FORMAT)
                                : "-"
                );

                table.addCell(
                        formatMoney(
                                payroll.getMonthlySalary()
                        )
                );

                table.addCell(
                        String.valueOf(
                                payroll.getWorkingDays()
                        )
                );

                table.addCell(
                        String.valueOf(
                                payroll.getPaidDays()
                        )
                );

                table.addCell(
                        String.valueOf(
                                payroll.getUnpaidDays()
                        )
                );

                table.addCell(
                        formatMoney(
                                payroll.getDeductions()
                        )
                );

                table.addCell(
                        formatMoney(
                                payroll.getNetSalary()
                        )
                );
            }

            document.add(table);

            document.close();

            return new ByteArrayResource(
                    output.toByteArray()
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate payroll PDF",
                    e
            );
        }
    }


    // =========================================================
    // PDF HELPERS
    // =========================================================

    private void addPdfTitle(
            Document document,
            String title) {

        Font font =
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        18,
                        Font.BOLD
                );

        Paragraph paragraph =
                new Paragraph(
                        title,
                        font
                );

        paragraph.setAlignment(
                Element.ALIGN_CENTER
        );

        paragraph.setSpacingAfter(18);

        document.add(paragraph);
    }


    private void addHeader(
            PdfPTable table,
            String... headers) {

        Font font =
                FontFactory.getFont(
                        FontFactory.HELVETICA_BOLD,
                        9,
                        Font.BOLD
                );

        for (String header : headers) {

            PdfPCell cell =
                    new PdfPCell(
                            new Phrase(
                                    header,
                                    font
                            )
                    );

            cell.setHorizontalAlignment(
                    Element.ALIGN_CENTER
            );

            cell.setPadding(6);

            table.addCell(cell);
        }
    }


    // =========================================================
    // EMPLOYEE EXCEL
    // =========================================================

    private ByteArrayResource createEmployeeExcel(
            List<Employee> employees) {

        try (
                Workbook workbook =
                        new XSSFWorkbook()
        ) {

            Sheet sheet =
                    workbook.createSheet(
                            "Employees"
                    );

            CellStyle headerStyle =
                    createHeaderStyle(workbook);

            Row header =
                    sheet.createRow(0);

            String[] columns = {
                    "ID",
                    "Name",
                    "Email",
                    "Phone",
                    "Department",
                    "Designation",
                    "Salary",
                    "Status"
            };

            createExcelHeader(
                    header,
                    headerStyle,
                    columns
            );

            int rowIndex = 1;

            for (Employee employee : employees) {

                Row row =
                        sheet.createRow(rowIndex++);

                setCell(
                        row,
                        0,
                        employee.getId()
                );

                setCell(
                        row,
                        1,
                        employee.getName()
                );

                setCell(
                        row,
                        2,
                        employee.getEmail()
                );

                setCell(
                        row,
                        3,
                        employee.getPhone()
                );

                setCell(
                        row,
                        4,
                        employee.getDepartment() != null
                                ? employee.getDepartment()
                                .getDepartmentName()
                                : "-"
                );

                setCell(
                        row,
                        5,
                        employee.getDesignation()
                );

                setCell(
                        row,
                        6,
                        employee.getSalary()
                );

                setCell(
                        row,
                        7,
                        employee.getStatus() != null
                                ? employee.getStatus().name()
                                : "-"
                );
            }

            autoSize(
                    sheet,
                    columns.length
            );

            return workbookResource(
                    workbook
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate employee Excel",
                    e
            );
        }
    }


    // =========================================================
    // ATTENDANCE EXCEL
    // =========================================================

    private ByteArrayResource createAttendanceExcel(
            List<Attendance> attendance) {

        try (
                Workbook workbook =
                        new XSSFWorkbook()
        ) {

            Sheet sheet =
                    workbook.createSheet(
                            "Attendance"
                    );

            CellStyle headerStyle =
                    createHeaderStyle(workbook);

            Row header =
                    sheet.createRow(0);

            String[] columns = {
                    "Employee",
                    "Date",
                    "Check In",
                    "Check Out",
                    "Working Hours",
                    "Status"
            };

            createExcelHeader(
                    header,
                    headerStyle,
                    columns
            );

            int rowIndex = 1;

            for (Attendance item : attendance) {

                Row row =
                        sheet.createRow(rowIndex++);

                Employee employee =
                        item.getEmployee();

                setCell(
                        row,
                        0,
                        employee != null
                                ? employee.getName()
                                : "-"
                );

                setCell(
                        row,
                        1,
                        item.getAttendanceDate() != null
                                ? item.getAttendanceDate()
                                .format(DATE_FORMAT)
                                : "-"
                );

                setCell(
                        row,
                        2,
                        item.getCheckIn() != null
                                ? item.getCheckIn()
                                .format(DATE_TIME_FORMAT)
                                : "-"
                );

                setCell(
                        row,
                        3,
                        item.getCheckOut() != null
                                ? item.getCheckOut()
                                .format(DATE_TIME_FORMAT)
                                : "-"
                );

                setCell(
                        row,
                        4,
                        item.getWorkingHours()
                );

                setCell(
                        row,
                        5,
                        item.getStatus() != null
                                ? item.getStatus().name()
                                : "-"
                );
            }

            autoSize(
                    sheet,
                    columns.length
            );

            return workbookResource(
                    workbook
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate attendance Excel",
                    e
            );
        }
    }


    // =========================================================
    // LEAVE EXCEL
    // =========================================================

    private ByteArrayResource createLeaveExcel(
            List<Leave> leaves) {

        try (
                Workbook workbook =
                        new XSSFWorkbook()
        ) {

            Sheet sheet =
                    workbook.createSheet(
                            "Leaves"
                    );

            CellStyle headerStyle =
                    createHeaderStyle(workbook);

            Row header =
                    sheet.createRow(0);

            String[] columns = {
                    "Employee",
                    "Leave Type",
                    "Start Date",
                    "End Date",
                    "Reason",
                    "Status",
                    "Applied At"
            };

            createExcelHeader(
                    header,
                    headerStyle,
                    columns
            );

            int rowIndex = 1;

            for (Leave leave : leaves) {

                Row row =
                        sheet.createRow(rowIndex++);

                Employee employee =
                        leave.getEmployee();

                setCell(
                        row,
                        0,
                        employee != null
                                ? employee.getName()
                                : "-"
                );

                setCell(
                        row,
                        1,
                        leave.getLeaveType() != null
                                ? leave.getLeaveType().name()
                                : "-"
                );

                setCell(
                        row,
                        2,
                        leave.getStartDate() != null
                                ? leave.getStartDate()
                                .format(DATE_FORMAT)
                                : "-"
                );

                setCell(
                        row,
                        3,
                        leave.getEndDate() != null
                                ? leave.getEndDate()
                                .format(DATE_FORMAT)
                                : "-"
                );

                setCell(
                        row,
                        4,
                        leave.getReason()
                );

                setCell(
                        row,
                        5,
                        leave.getStatus() != null
                                ? leave.getStatus().name()
                                : "-"
                );

                setCell(
                        row,
                        6,
                        leave.getAppliedAt() != null
                                ? leave.getAppliedAt()
                                .format(DATE_TIME_FORMAT)
                                : "-"
                );
            }

            autoSize(
                    sheet,
                    columns.length
            );

            return workbookResource(
                    workbook
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate leave Excel",
                    e
            );
        }
    }


    // =========================================================
    // PAYROLL EXCEL
    // =========================================================

    private ByteArrayResource createPayrollExcel(
            List<Payroll> payrolls) {

        try (
                Workbook workbook =
                        new XSSFWorkbook()
        ) {

            Sheet sheet =
                    workbook.createSheet(
                            "Payroll"
                    );

            CellStyle headerStyle =
                    createHeaderStyle(workbook);

            Row header =
                    sheet.createRow(0);

            String[] columns = {
                    "Employee",
                    "Payroll Month",
                    "Monthly Salary",
                    "Working Days",
                    "Paid Days",
                    "Unpaid Days",
                    "Per Day Salary",
                    "Deductions",
                    "Net Salary",
                    "Status"
            };

            createExcelHeader(
                    header,
                    headerStyle,
                    columns
            );

            int rowIndex = 1;

            for (Payroll payroll : payrolls) {

                Row row =
                        sheet.createRow(rowIndex++);

                Employee employee =
                        payroll.getEmployee();

                setCell(
                        row,
                        0,
                        employee != null
                                ? employee.getName()
                                : "-"
                );

                setCell(
                        row,
                        1,
                        payroll.getPayrollMonth() != null
                                ? payroll.getPayrollMonth()
                                .format(DATE_FORMAT)
                                : "-"
                );

                setCell(
                        row,
                        2,
                        payroll.getMonthlySalary()
                );

                setCell(
                        row,
                        3,
                        payroll.getWorkingDays()
                );

                setCell(
                        row,
                        4,
                        payroll.getPaidDays()
                );

                setCell(
                        row,
                        5,
                        payroll.getUnpaidDays()
                );

                setCell(
                        row,
                        6,
                        payroll.getPerDaySalary()
                );

                setCell(
                        row,
                        7,
                        payroll.getDeductions()
                );

                setCell(
                        row,
                        8,
                        payroll.getNetSalary()
                );

                setCell(
                        row,
                        9,
                        payroll.getStatus() != null
                                ? payroll.getStatus().name()
                                : "-"
                );
            }

            autoSize(
                    sheet,
                    columns.length
            );

            return workbookResource(
                    workbook
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Unable to generate payroll Excel",
                    e
            );
        }
    }


    // =========================================================
    // EXCEL HELPERS
    // =========================================================

    private CellStyle createHeaderStyle(
            Workbook workbook) {

        CellStyle style =
                workbook.createCellStyle();

        org.apache.poi.ss.usermodel.Font font =
                workbook.createFont();

        font.setBold(true);

        style.setFont(font);

        return style;
    }


    private void createExcelHeader(
            Row row,
            CellStyle style,
            String... headers) {

        for (
                int i = 0;
                i < headers.length;
                i++
        ) {

            Cell cell =
                    row.createCell(i);

            cell.setCellValue(
                    headers[i]
            );

            cell.setCellStyle(style);
        }
    }


    private void setCell(
            Row row,
            int index,
            Object value) {

        Cell cell =
                row.createCell(index);

        if (value == null) {

            cell.setCellValue("");

        } else if (value instanceof Number number) {

            cell.setCellValue(
                    number.doubleValue()
            );

        } else {

            cell.setCellValue(
                    String.valueOf(value)
            );
        }
    }


    private void autoSize(
            Sheet sheet,
            int columnCount) {

        for (
                int i = 0;
                i < columnCount;
                i++
        ) {

            sheet.autoSizeColumn(i);
        }
    }


    private ByteArrayResource workbookResource(
            Workbook workbook)
            throws Exception {

        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        workbook.write(output);

        return new ByteArrayResource(
                output.toByteArray()
        );
    }


    // =========================================================
    // COMMON HELPERS
    // =========================================================

    private String safe(String value) {

        return value == null ||
                value.isBlank()
                ? "-"
                : value;
    }


    private String formatMoney(
            Double value) {

        if (value == null) {
            return "₹0.00";
        }

        return "₹" +
                String.format(
                        "%.2f",
                        value
                );
    }
}