package com.p1nova.erp.dto.demo;

import lombok.Data;
import lombok.Builder;

@Data
@Builder
public class DemoReportResponseDTO {

    private long totalEmployees;

    private long totalAttendanceRecords;

    private long totalLeaves;

    private long totalPayrolls;

    private long paidPayrolls;

    private long generatedPayrolls;

    private double totalMonthlySalary;
}