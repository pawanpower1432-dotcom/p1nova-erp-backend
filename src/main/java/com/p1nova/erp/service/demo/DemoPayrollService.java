package com.p1nova.erp.service.demo;

import com.p1nova.erp.dto.demo.DemoPayrollDTO;

import java.util.List;

public interface DemoPayrollService {

    List<DemoPayrollDTO> getAllDemoPayroll();

    DemoPayrollDTO getDemoPayrollById(Long id);

    List<DemoPayrollDTO> getEmployeeDemoPayroll(Long employeeId);
}