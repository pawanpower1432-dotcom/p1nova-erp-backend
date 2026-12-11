package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.DepartmentRequestDTO;
import com.p1nova.erp.dto.DepartmentResponseDTO;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.service.DepartmentService;
import org.springframework.stereotype.Service;
import com.p1nova.erp.entity.Department;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    @Autowired
    private  DepartmentRepository departmentRepository;

    @Override
    public DepartmentResponseDTO saveDepartment(DepartmentRequestDTO requestDTO) {

        Department department = mapToEntity(requestDTO);

        if (departmentRepository.existsByDepartmentCode(
                requestDTO.getDepartmentCode())) {

            throw new BadRequestException(
                    "Department code already exists");
        }

        Department savedDepartment = departmentRepository.save(department);

        return mapToResponse(savedDepartment);
    }

    @Override
    public List<DepartmentResponseDTO> getAllDepartments() {

        List<Department> departments = departmentRepository.findAll();

        return departments.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public DepartmentResponseDTO getDepartmentById(Long id) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Department not found with id: " + id));

        return mapToResponse(department);
    }

    @Override
    public DepartmentResponseDTO updateDepartment(
            Long id,
            DepartmentRequestDTO requestDTO) {

        Department existingDepartment = departmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department not found with id: " + id));

        if (!existingDepartment.getDepartmentCode()
                .equals(requestDTO.getDepartmentCode())
                && departmentRepository.existsByDepartmentCode(
                requestDTO.getDepartmentCode())) {

            throw new BadRequestException(
                    "Department code already exists");
        }

        existingDepartment.setDepartmentName(
                requestDTO.getDepartmentName());

        existingDepartment.setDepartmentCode(
                requestDTO.getDepartmentCode());

        Department updatedDepartment =
                departmentRepository.save(existingDepartment);

        return mapToResponse(updatedDepartment);
    }

    @Override
    public void deleteDepartment(Long id) {

        Department department = departmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Department not found with id: " + id));

        if (department.getEmployees() != null
                && !department.getEmployees().isEmpty()) {

            throw new BadRequestException(
                    "Department cannot be deleted while employees are assigned to it");
        }

        departmentRepository.delete(department);
    }

    private Department mapToEntity(DepartmentRequestDTO dto) {

        Department department = new Department();

        department.setDepartmentName(dto.getDepartmentName());
        department.setDepartmentCode(dto.getDepartmentCode());

        return department;
    }

    private DepartmentResponseDTO mapToResponse(Department department) {

        DepartmentResponseDTO dto = new DepartmentResponseDTO();

        dto.setId(department.getId());
        dto.setDepartmentName(department.getDepartmentName());
        dto.setDepartmentCode(department.getDepartmentCode());

        return dto;
    }
}