package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.SalaryHistoryRequestDTO;
import com.p1nova.erp.dto.SalaryHistoryResponseDTO;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.SalaryHistory;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.SalaryHistoryRepository;
import com.p1nova.erp.service.AuditLogService;
import com.p1nova.erp.service.SalaryHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.p1nova.erp.entity.User;
import com.p1nova.erp.enums.Role;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.p1nova.erp.repository.UserRepository;
import java.util.List;

@Service
public class SalaryHistoryServiceImpl
        implements SalaryHistoryService {

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private SalaryHistoryRepository salaryHistoryRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public SalaryHistoryResponseDTO createSalary(
            SalaryHistoryRequestDTO request) {

        Employee employee =
                employeeRepository.findById(request.getEmployeeId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"));

        if (salaryHistoryRepository
                .findByEmployeeIdAndEffectiveFrom(
                        request.getEmployeeId(),
                        request.getEffectiveFrom())
                .isPresent()) {

            throw new BadRequestException(
                    "Salary already exists for this effective date");
        }

        salaryHistoryRepository
                .findFirstByEmployeeIdOrderByEffectiveFromDesc(
                        employee.getId())
                .ifPresent(previous -> {

                    if (!previous.getEffectiveFrom()
                            .isBefore(request.getEffectiveFrom())) {

                        throw new BadRequestException(
                                "New salary effective date must be after previous salary date");
                    }

                    previous.setEffectiveTo(
                            request.getEffectiveFrom().minusDays(1));

                    salaryHistoryRepository.save(previous);
                });

        SalaryHistory salary = new SalaryHistory();

        salary.setEmployee(employee);
        salary.setMonthlySalary(request.getMonthlySalary());
        salary.setEffectiveFrom(request.getEffectiveFrom());

        SalaryHistory saved =
                salaryHistoryRepository.save(salary);

        auditLogService.createAuditLog(
                "SYSTEM",
                "CREATE",
                "SALARY",
                "SalaryHistory",
                saved.getId(),
                "Salary history created for employee: "
                        + saved.getEmployee().getName()
        );

        return convertToResponse(saved);
    }

    @Override
    public List<SalaryHistoryResponseDTO> getAllSalaryHistory() {

        return salaryHistoryRepository.findAll()
                .stream()
                .sorted((s1, s2) ->
                        s2.getEffectiveFrom()
                                .compareTo(s1.getEffectiveFrom()))
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public List<SalaryHistoryResponseDTO>
    getEmployeeSalaryHistory(Long employeeId) {

        User user = getCurrentUser();

        if (user.getRole() == Role.EMPLOYEE
                || user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null
                    || !user.getEmployee()
                    .getId()
                    .equals(employeeId)) {

                throw new AccessDeniedException(
                        "You can access only your own salary history");
            }

        } else if (user.getRole() != Role.CEO
                && user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Access denied");
        }

        employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found"));

        return salaryHistoryRepository
                .findByEmployeeIdOrderByEffectiveFromDesc(
                        employeeId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public SalaryHistoryResponseDTO getCurrentSalary(
            Long employeeId) {

        User user = getCurrentUser();

        if (user.getRole() == Role.EMPLOYEE
                || user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null
                    || !user.getEmployee()
                    .getId()
                    .equals(employeeId)) {

                throw new AccessDeniedException(
                        "You can access only your own salary information");
            }

        } else if (user.getRole() != Role.CEO
                && user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Access denied");
        }

        employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found"));

        SalaryHistory salary =
                salaryHistoryRepository
                        .findFirstByEmployeeIdAndEffectiveFromLessThanEqualOrderByEffectiveFromDesc(
                                employeeId,
                                java.time.LocalDate.now())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Salary not found"));

        return convertToResponse(salary);
    }

    @Override
    public SalaryHistoryResponseDTO updateSalary(
            Long id,
            SalaryHistoryRequestDTO request) {

        SalaryHistory salary =
                salaryHistoryRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Salary record not found"));

        if (!salary.getEmployee().getId()
                .equals(request.getEmployeeId())) {

            throw new BadRequestException(
                    "Employee cannot be changed for salary history");
        }

        salary.setMonthlySalary(
                request.getMonthlySalary());

        SalaryHistory updated =
                salaryHistoryRepository.save(salary);

        auditLogService.createAuditLog(
                "SYSTEM",
                "UPDATE",
                "SALARY",
                "SalaryHistory",
                updated.getId(),
                "Salary history updated for employee: "
                        + updated.getEmployee().getName()
        );

        return convertToResponse(updated);
    }

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication required");
        }

        return userRepository
                .findByUsername(
                        authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));
    }

    private SalaryHistoryResponseDTO convertToResponse(
            SalaryHistory salary) {

        return new SalaryHistoryResponseDTO(
                salary.getId(),
                salary.getEmployee().getId(),
                salary.getEmployee().getName(),
                salary.getMonthlySalary(),
                salary.getEffectiveFrom(),
                salary.getEffectiveTo()
        );
    }
}