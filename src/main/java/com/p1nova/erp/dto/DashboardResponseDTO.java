package com.p1nova.erp.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardResponseDTO {

    private long totalEmployees;

    private long presentToday;

    private long absentToday;

    private long pendingLeaves;

    private long approvedLeaves;

    private long rejectedLeaves;

    private long totalPayrolls;

    private long paidPayrolls;

    private long generatedPayrolls;

    private double totalMonthlySalary;
}