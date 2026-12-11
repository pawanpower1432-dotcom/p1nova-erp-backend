package com.p1nova.erp.service;

import com.p1nova.erp.dto.LeaveRequestDTO;
import com.p1nova.erp.dto.LeaveResponseDTO;

import java.util.List;

public interface LeaveService {

    LeaveResponseDTO applyLeave(LeaveRequestDTO request);

    List<LeaveResponseDTO> getAllLeaves();

    LeaveResponseDTO getLeaveById(Long id);

    List<LeaveResponseDTO> getEmployeeLeaves(Long employeeId);

    LeaveResponseDTO approveLeave(Long id);

    LeaveResponseDTO rejectLeave(Long id);
}