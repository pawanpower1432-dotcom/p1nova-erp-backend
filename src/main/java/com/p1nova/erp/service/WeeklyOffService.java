package com.p1nova.erp.service;

import com.p1nova.erp.dto.WeeklyOffResponseDTO;

import java.time.LocalDate;
import java.util.List;

public interface WeeklyOffService {

    List<WeeklyOffResponseDTO> generateWeeklyOff(LocalDate weekStartDate);

    List<WeeklyOffResponseDTO> getWeeklyOff(LocalDate weekStartDate);

    WeeklyOffResponseDTO getEmployeeWeeklyOff(
            Long employeeId,
            LocalDate weekStartDate
    );
}