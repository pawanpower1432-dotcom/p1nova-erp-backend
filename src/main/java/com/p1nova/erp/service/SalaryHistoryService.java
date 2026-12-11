package com.p1nova.erp.service;

import com.p1nova.erp.dto.SalaryHistoryRequestDTO;
import com.p1nova.erp.dto.SalaryHistoryResponseDTO;

import java.util.List;

public interface SalaryHistoryService {

    SalaryHistoryResponseDTO createSalary(
            SalaryHistoryRequestDTO request);

    List<SalaryHistoryResponseDTO> getAllSalaryHistory();

    List<SalaryHistoryResponseDTO> getEmployeeSalaryHistory(
            Long employeeId);

    SalaryHistoryResponseDTO getCurrentSalary(
            Long employeeId);

    SalaryHistoryResponseDTO updateSalary(
            Long id,
            SalaryHistoryRequestDTO request);
}