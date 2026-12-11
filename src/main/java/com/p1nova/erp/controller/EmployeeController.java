package com.p1nova.erp.controller;

import com.p1nova.erp.dto.EmployeeRequestDTO;
import com.p1nova.erp.dto.EmployeeResponseDTO;
import com.p1nova.erp.enums.EmployeeStatus;
import com.p1nova.erp.service.EmployeeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@SecurityRequirement(name = "BearerAuth")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @PostMapping
    public EmployeeResponseDTO saveEmployee(
            @Valid @RequestBody EmployeeRequestDTO requestDTO) {

        return employeeService.saveEmployee(requestDTO);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping
    public List<EmployeeResponseDTO> getAllEmployees() {

        return employeeService.getAllEmployees();
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/search")
    public List<EmployeeResponseDTO> searchEmployees(
            @RequestParam String keyword) {

        return employeeService.searchEmployees(keyword);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD')")
    @GetMapping("/available-for-team")
    public List<EmployeeResponseDTO> getEmployeesAvailableForTeam() {

        return employeeService.getEmployeesAvailableForTeam();
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD','EMPLOYEE')")
    @GetMapping("/{id}")
    public EmployeeResponseDTO getEmployeeById(
            @PathVariable Long id) {

        return employeeService.getEmployeeById(id);
    }

    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    @PutMapping("/{id}")
    public EmployeeResponseDTO updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDTO requestDTO) {

        return employeeService.updateEmployee(id, requestDTO);
    }

    @PreAuthorize("hasAnyRole('CEO','HR')")
    @PatchMapping("/{id}/status")
    public EmployeeResponseDTO updateEmployeeStatus(
            @PathVariable Long id,
            @RequestParam EmployeeStatus status) {

        return employeeService.updateEmployeeStatus(
                id,
                status
        );
    }
}