package com.p1nova.erp.service;

import com.p1nova.erp.dto.AttendanceRequestDTO;
import com.p1nova.erp.dto.AttendanceResponseDTO;

import java.util.List;

public interface AttendanceService {

    AttendanceResponseDTO checkIn(AttendanceRequestDTO request);

    AttendanceResponseDTO checkOut(Long employeeId);

    AttendanceResponseDTO getAttendanceById(Long id);

    List<AttendanceResponseDTO> getAllAttendance();

    List<AttendanceResponseDTO> getEmployeeAttendance(Long employeeId);
}