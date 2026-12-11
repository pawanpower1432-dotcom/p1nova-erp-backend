package com.p1nova.erp.service.demo;

import com.p1nova.erp.dto.demo.DemoAttendanceDTO;

import java.util.List;

public interface DemoAttendanceService {

    List<DemoAttendanceDTO> getAllAttendance();

    DemoAttendanceDTO getAttendanceById(Long id);

    List<DemoAttendanceDTO> getEmployeeAttendance(Long employeeId);
}