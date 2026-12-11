package com.p1nova.erp.service.demo;

import com.p1nova.erp.dto.demo.DemoLeaveDTO;

import java.util.List;

public interface DemoLeaveService {

    List<DemoLeaveDTO> getAllDemoLeaves();

    DemoLeaveDTO getDemoLeaveById(Long id);

    List<DemoLeaveDTO> getEmployeeDemoLeaves(Long employeeId);
}