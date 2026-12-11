package com.p1nova.erp.service;

import com.p1nova.erp.dto.PayrollRequestDTO;
import com.p1nova.erp.dto.PayrollResponseDTO;

import java.util.List;

public interface PayrollService {

    PayrollResponseDTO generatePayroll(
            PayrollRequestDTO request);

    List<PayrollResponseDTO> getAllPayroll();

    PayrollResponseDTO getPayrollById(Long id);

    List<PayrollResponseDTO> getEmployeePayroll(
            Long employeeId);

    PayrollResponseDTO markAsPaid(Long id);
}