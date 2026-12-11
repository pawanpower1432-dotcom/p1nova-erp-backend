package com.p1nova.erp.controller;

import com.p1nova.erp.dto.DepartmentRequestDTO;
import com.p1nova.erp.dto.DepartmentResponseDTO;
import com.p1nova.erp.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @PreAuthorize("hasAnyRole('CEO','HR')")
    @PostMapping
    public DepartmentResponseDTO saveDepartment(
            @Valid @RequestBody DepartmentRequestDTO requestDTO) {

        return departmentService.saveDepartment(requestDTO);
    }

    @GetMapping
    public List<DepartmentResponseDTO> getAllDepartments() {
        return departmentService.getAllDepartments();
    }

    @GetMapping("/{id}")
    public DepartmentResponseDTO getDepartmentById(@PathVariable Long id) {
        return departmentService.getDepartmentById(id);
    }

    @PreAuthorize("hasAnyRole('CEO','HR')")
    @PutMapping("/{id}")
    public DepartmentResponseDTO updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody DepartmentRequestDTO requestDTO) {

        return departmentService.updateDepartment(id, requestDTO);
    }

    @PreAuthorize("hasAnyRole('CEO','HR')")
    @DeleteMapping("/{id}")
    public String deleteDepartment(@PathVariable Long id) {

        departmentService.deleteDepartment(id);

        return "Department deleted successfully";
    }
}