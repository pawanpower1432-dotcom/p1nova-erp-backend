package com.p1nova.erp.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReportResponseDTO {

    private long totalEmployees;
    private long totalAttendanceRecords;
    private long totalLeaves;
    private long totalPayrolls;
    private long paidPayrolls;
    private long generatedPayrolls;
    private double totalMonthlySalary;
}