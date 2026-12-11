package com.p1nova.erp.service;

import com.p1nova.erp.dto.EmployeeRequestDTO;
import com.p1nova.erp.dto.EmployeeResponseDTO;
import com.p1nova.erp.enums.EmployeeStatus;

import java.util.List;

public interface EmployeeService {

    EmployeeResponseDTO saveEmployee(EmployeeRequestDTO requestDTO);

    List<EmployeeResponseDTO> getAllEmployees();

    EmployeeResponseDTO getEmployeeById(Long id);

    EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO requestDTO);

    EmployeeResponseDTO updateEmployeeStatus(Long id,
                                             EmployeeStatus status);

    List<EmployeeResponseDTO> getEmployeesAvailableForTeam();

    List<EmployeeResponseDTO> searchEmployees(String keyword);


}