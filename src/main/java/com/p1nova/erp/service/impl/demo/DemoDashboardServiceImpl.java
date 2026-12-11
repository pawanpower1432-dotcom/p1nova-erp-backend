package com.p1nova.erp.service.impl.demo;

import com.p1nova.erp.dto.demo.DemoDashboardDTO;
import com.p1nova.erp.service.demo.DemoDashboardService;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class DemoDashboardServiceImpl implements DemoDashboardService {

    @Override
    public DemoDashboardDTO getDashboard() {

        Map<String, Long> departmentSummary =
                new LinkedHashMap<>();

        departmentSummary.put("Engineering", 45L);
        departmentSummary.put("HR", 12L);
        departmentSummary.put("Finance", 18L);
        departmentSummary.put("Sales", 30L);
        departmentSummary.put("Operations", 15L);

        return new DemoDashboardDTO(
                120,
                108,
                12,
                8,
                new BigDecimal("1850000.00"),
                departmentSummary
        );
    }
}