package com.p1nova.erp.dto.demo;

import java.math.BigDecimal;
import java.util.Map;

public record DemoDashboardDTO(

        long totalEmployees,

        long presentToday,

        long absentToday,

        long pendingLeaves,

        BigDecimal monthlyPayroll,

        Map<String, Long> departmentSummary

) {}