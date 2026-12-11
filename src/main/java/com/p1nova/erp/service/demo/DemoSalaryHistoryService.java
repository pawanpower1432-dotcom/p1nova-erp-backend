package com.p1nova.erp.service.demo;

import com.p1nova.erp.dto.demo.DemoSalaryHistoryDTO;
import java.util.List;

public interface DemoSalaryHistoryService {

    List<DemoSalaryHistoryDTO> getAllDemoSalaryHistory();

    DemoSalaryHistoryDTO getDemoSalaryHistoryById(Long id);

    List<DemoSalaryHistoryDTO> getDemoSalaryHistoryByEmployeeId(Long employeeId);

    DemoSalaryHistoryDTO getCurrentDemoSalaryByEmployeeId(Long employeeId);
}