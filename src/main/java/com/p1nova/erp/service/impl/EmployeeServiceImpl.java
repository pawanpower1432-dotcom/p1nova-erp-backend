package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.EmployeeRequestDTO;
import com.p1nova.erp.dto.EmployeeResponseDTO;
import com.p1nova.erp.entity.*;
import com.p1nova.erp.enums.EmployeeStatus;
import com.p1nova.erp.enums.Role;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.DepartmentRepository;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.TeamMemberRepository;
import com.p1nova.erp.repository.TeamRepository;
import com.p1nova.erp.repository.UserRepository;
import com.p1nova.erp.repository.ShiftRepository;
import com.p1nova.erp.service.AuditLogService;
import com.p1nova.erp.service.EmployeeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private ShiftRepository shiftRepository;

    @Override
    public EmployeeResponseDTO saveEmployee(
            EmployeeRequestDTO requestDTO) {

        Employee employee =
                mapToEntity(requestDTO);

        Employee savedEmployee =
                employeeRepository.save(employee);

        String username =
                savedEmployee.getEmail();

        String temporaryPassword =
                "P1nova@" + savedEmployee.getId();

        User user = new User();

        user.setUsername(username);

        user.setPassword(
                passwordEncoder.encode(
                        temporaryPassword
                )
        );

        user.setRole(Role.EMPLOYEE);

        user.setEmployee(savedEmployee);

        user.setMustChangePassword(true);

        userRepository.save(user);

        auditLogService.createAuditLog(
                "SYSTEM",
                "CREATE",
                "EMPLOYEE",
                "Employee",
                savedEmployee.getId(),
                "Employee created: " +
                        savedEmployee.getName()
        );

        return mapToResponse(savedEmployee);
    }

    @Override
    public List<EmployeeResponseDTO> getAllEmployees() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        String username =
                authentication.getName();

        User user =
                userRepository.findByUsername(username)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        if (user.getRole() == Role.EMPLOYEE) {

            if (user.getEmployee() == null) {

                throw new ResourceNotFoundException(
                        "Employee profile not linked to user"
                );
            }

            return List.of(
                    mapToResponse(
                            user.getEmployee()
                    )
            );
        }

        if (user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null) {

                throw new ResourceNotFoundException(
                        "Team Lead profile not linked to user"
                );
            }

            Long teamLeadId =
                    user.getEmployee().getId();

            Team team =
                    teamRepository.findAll()
                            .stream()
                            .filter(existingTeam ->
                                    existingTeam.getTeamLead() != null &&
                                            existingTeam
                                                    .getTeamLead()
                                                    .getId()
                                                    .equals(teamLeadId)
                            )
                            .findFirst()
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "No team assigned to this Team Lead"
                                    )
                            );

            List<Employee> employees =
                    teamMemberRepository
                            .findByTeamId(team.getId())
                            .stream()
                            .map(TeamMember::getEmployee)
                            .collect(
                                    java.util.stream.Collectors
                                            .toList()
                            );

            employees.add(
                    user.getEmployee()
            );

            return employees.stream()
                    .distinct()
                    .map(this::mapToResponse)
                    .toList();
        }

        List<Employee> employees =
                employeeRepository.findAll();

        return employees.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<EmployeeResponseDTO> searchEmployees(
            String keyword) {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        String username =
                authentication.getName();

        User user =
                userRepository.findByUsername(username)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        String searchKeyword =
                keyword == null
                        ? ""
                        : keyword.trim();

        if (searchKeyword.isEmpty()) {
            return getAllEmployees();
        }

        List<Employee> employees =
                employeeRepository
                        .findByNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPhoneContainingOrDesignationContainingIgnoreCase(
                                searchKeyword,
                                searchKeyword,
                                searchKeyword,
                                searchKeyword
                        );

        if (user.getRole() == Role.EMPLOYEE) {

            if (user.getEmployee() == null) {

                throw new ResourceNotFoundException(
                        "Employee profile not linked to user"
                );
            }

            Long ownEmployeeId =
                    user.getEmployee().getId();

            return employees.stream()
                    .filter(employee ->
                            employee.getId()
                                    .equals(ownEmployeeId)
                    )
                    .map(this::mapToResponse)
                    .toList();
        }

        if (user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null) {

                throw new ResourceNotFoundException(
                        "Team Lead profile not linked to user"
                );
            }

            Long teamLeadId =
                    user.getEmployee().getId();

            Team team =
                    teamRepository.findAll()
                            .stream()
                            .filter(existingTeam ->
                                    existingTeam.getTeamLead() != null &&
                                            existingTeam
                                                    .getTeamLead()
                                                    .getId()
                                                    .equals(teamLeadId)
                            )
                            .findFirst()
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "No team assigned to this Team Lead"
                                    )
                            );

            Long teamId =
                    team.getId();

            return employees.stream()
                    .filter(employee ->
                            employee.getId()
                                    .equals(teamLeadId)
                                    ||
                                    teamMemberRepository
                                            .existsByTeamIdAndEmployeeId(
                                                    teamId,
                                                    employee.getId()
                                            )
                    )
                    .map(this::mapToResponse)
                    .toList();
        }

        return employees.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public List<EmployeeResponseDTO>
    getEmployeesAvailableForTeam() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        String username =
                authentication.getName();

        User user =
                userRepository.findByUsername(username)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        if (user.getRole() != Role.CEO &&
                user.getRole() != Role.MANAGER &&
                user.getRole() != Role.HR &&
                user.getRole() != Role.TEAM_LEAD) {

            throw new AccessDeniedException(
                    "You do not have permission to view employees."
            );
        }

        List<Employee> allEmployees =
                employeeRepository.findAll();

        java.util.Set<Long> employeeRoleIds =
                userRepository.findAll()
                        .stream()
                        .filter(existingUser ->
                                existingUser.getRole()
                                        == Role.EMPLOYEE)
                        .map(User::getEmployee)
                        .filter(
                                java.util.Objects::nonNull
                        )
                        .map(Employee::getId)
                        .collect(
                                java.util.stream.Collectors
                                        .toSet()
                        );

        java.util.Set<Long> assignedEmployeeIds =
                teamMemberRepository.findAll()
                        .stream()
                        .map(TeamMember::getEmployee)
                        .filter(
                                java.util.Objects::nonNull
                        )
                        .map(Employee::getId)
                        .collect(
                                java.util.stream.Collectors
                                        .toSet()
                        );

        return allEmployees.stream()
                .filter(employee ->
                        employeeRoleIds.contains(
                                employee.getId()
                        )
                )
                .filter(employee ->
                        !assignedEmployeeIds.contains(
                                employee.getId()
                        )
                )
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public EmployeeResponseDTO getEmployeeById(
            Long id) {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        User user =
                userRepository.findByUsername(
                                authentication.getName()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        Employee employee =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found with id: " +
                                                id
                                ));

        if (user.getRole() == Role.EMPLOYEE) {

            if (user.getEmployee() == null ||
                    !user.getEmployee()
                            .getId()
                            .equals(id)) {

                throw new AccessDeniedException(
                        "Employees can access only their own profile"
                );
            }
        }

        if (user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null) {

                throw new AccessDeniedException(
                        "Team Lead profile not linked"
                );
            }

            Long teamLeadId =
                    user.getEmployee().getId();

            Team team =
                    teamRepository.findAll()
                            .stream()
                            .filter(existingTeam ->
                                    existingTeam.getTeamLead() != null &&
                                            existingTeam
                                                    .getTeamLead()
                                                    .getId()
                                                    .equals(teamLeadId)
                            )
                            .findFirst()
                            .orElseThrow(() ->
                                    new ResourceNotFoundException(
                                            "No team assigned to this Team Lead"
                                    )
                            );

            boolean isOwn =
                    teamLeadId.equals(id);

            boolean isTeamMember =
                    teamMemberRepository
                            .existsByTeamIdAndEmployeeId(
                                    team.getId(),
                                    id
                            );

            if (!isOwn && !isTeamMember) {

                throw new AccessDeniedException(
                        "Team Leads can access only their own or team employee profiles"
                );
            }
        }

        return mapToResponse(employee);
    }

    @Override
    public EmployeeResponseDTO updateEmployee(
            Long id,
            EmployeeRequestDTO requestDTO) {

        Employee existingEmployee =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found with id: " +
                                                id
                                ));

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        User currentUser =
                userRepository.findByUsername(
                                authentication.getName()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                ));

        Shift requestedShift =
                shiftRepository.findById(
                                requestDTO.getShiftId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Shift not found with id: " +
                                                requestDTO.getShiftId()
                                ));

        Long currentShiftId =
                existingEmployee.getShift() != null
                        ? existingEmployee.getShift().getId()
                        : null;

        boolean shiftChanged =
                !java.util.Objects.equals(
                        currentShiftId,
                        requestedShift.getId()
                );

        if (shiftChanged) {

            if (currentUser.getRole() == Role.MANAGER) {
                // Manager can assign/change shifts
                // for any employee.
            } else if (currentUser.getRole() ==
                    Role.TEAM_LEAD) {

                if (currentUser.getEmployee() == null) {

                    throw new AccessDeniedException(
                            "Team Lead profile not linked"
                    );
                }

                Long teamLeadId =
                        currentUser.getEmployee().getId();

                Team team =
                        teamRepository.findAll()
                                .stream()
                                .filter(existingTeam ->
                                        existingTeam
                                                .getTeamLead() != null &&
                                                existingTeam
                                                        .getTeamLead()
                                                        .getId()
                                                        .equals(teamLeadId)
                                )
                                .findFirst()
                                .orElseThrow(() ->
                                        new ResourceNotFoundException(
                                                "No team assigned to this Team Lead"
                                        )
                                );

                boolean isOwn =
                        teamLeadId.equals(id);

                boolean isTeamMember =
                        teamMemberRepository
                                .existsByTeamIdAndEmployeeId(
                                        team.getId(),
                                        id
                                );

                if (!isOwn && !isTeamMember) {

                    throw new AccessDeniedException(
                            "Team Leads can assign shifts only to their own team employees"
                    );
                }

            } else {

                throw new AccessDeniedException(
                        "You do not have permission to assign employee shifts"
                );
            }
        }

        existingEmployee.setName(
                requestDTO.getName()
        );

        existingEmployee.setEmail(
                requestDTO.getEmail()
        );

        existingEmployee.setPhone(
                requestDTO.getPhone()
        );

        existingEmployee.setGender(requestDTO.getGender());

        Department department =
                departmentRepository
                        .findById(
                                requestDTO.getDepartmentId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Department not found with id: " +
                                                requestDTO.getDepartmentId()
                                ));

        existingEmployee.setDepartment(
                department
        );

        existingEmployee.setShift(
                requestedShift
        );

        existingEmployee.setDesignation(
                requestDTO.getDesignation()
        );

        existingEmployee.setSalary(
                requestDTO.getSalary()
        );

        Employee updatedEmployee =
                employeeRepository.save(
                        existingEmployee
                );

        auditLogService.createAuditLog(
                "SYSTEM",
                "UPDATE",
                "EMPLOYEE",
                "Employee",
                updatedEmployee.getId(),
                "Employee updated: " +
                        updatedEmployee.getName()
        );

        return mapToResponse(
                updatedEmployee
        );
    }

    @Override
    public EmployeeResponseDTO updateEmployeeStatus(
            Long id,
            EmployeeStatus status) {

        Employee employee =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found with id: " +
                                                id
                                ));

        employee.setStatus(status);

        Employee updatedEmployee =
                employeeRepository.save(employee);

        auditLogService.createAuditLog(
                "SYSTEM",
                "STATUS_UPDATE",
                "EMPLOYEE",
                "Employee",
                updatedEmployee.getId(),
                "Employee status changed to: " +
                        status
        );

        return mapToResponse(
                updatedEmployee
        );
    }

    private Employee mapToEntity(
            EmployeeRequestDTO dto) {

        Employee employee =
                new Employee();

        employee.setName(
                dto.getName()
        );

        employee.setEmail(
                dto.getEmail()
        );

        employee.setPhone(
                dto.getPhone()
        );

        employee.setGender(dto.getGender());

        Department department =
                departmentRepository.findById(
                                dto.getDepartmentId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Department not found with id: " +
                                                dto.getDepartmentId()
                                ));

        employee.setDepartment(
                department
        );

        Shift shift =
                shiftRepository.findById(
                                dto.getShiftId()
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Shift not found with id: " +
                                                dto.getShiftId()
                                ));

        employee.setShift(
                shift
        );

        employee.setDesignation(
                dto.getDesignation()
        );

        employee.setSalary(
                dto.getSalary()
        );

        employee.setStatus(
                EmployeeStatus.ACTIVE
        );

        return employee;
    }

    private EmployeeResponseDTO mapToResponse(
            Employee employee) {

        EmployeeResponseDTO dto =
                new EmployeeResponseDTO();

        dto.setId(
                employee.getId()
        );

        dto.setName(
                employee.getName()
        );

        dto.setEmail(
                employee.getEmail()
        );

        dto.setPhone(
                employee.getPhone()
        );

        dto.setGender(employee.getGender());

        dto.setDepartmentId(
                employee.getDepartment().getId()
        );

        dto.setDepartmentName(
                employee.getDepartment()
                        .getDepartmentName()
        );

        if (employee.getShift() != null) {

            dto.setShiftId(
                    employee.getShift().getId()
            );

            dto.setShiftName(
                    employee.getShift().getName()
            );
        }

        dto.setDesignation(
                employee.getDesignation()
        );

        dto.setSalary(
                employee.getSalary()
        );

        dto.setStatus(
                employee.getStatus()
        );

        dto.setProfilePhotoUrl(
                employee.getProfilePhotoUrl()
        );

        dto.setCreatedAt(
                employee.getCreatedAt()
        );

        return dto;
    }
}