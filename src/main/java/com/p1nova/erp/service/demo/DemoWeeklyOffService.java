package com.p1nova.erp.service.demo;

import com.p1nova.erp.dto.demo.DemoWeeklyOffDTO;

import java.time.LocalDate;
import java.util.List;

public interface DemoWeeklyOffService {

    List<DemoWeeklyOffDTO> getWeeklyOff(LocalDate weekStartDate);

    DemoWeeklyOffDTO getEmployeeWeeklyOff(
            Long employeeId,
            LocalDate weekStartDate
    );
}