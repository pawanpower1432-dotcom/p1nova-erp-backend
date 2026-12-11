package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.LeaveRequestDTO;
import com.p1nova.erp.dto.LeaveResponseDTO;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.Leave;
import com.p1nova.erp.enums.LeaveStatus;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.LeaveRepository;
import com.p1nova.erp.service.AuditLogService;
import com.p1nova.erp.service.LeaveService;
import com.p1nova.erp.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.p1nova.erp.entity.User;
import com.p1nova.erp.enums.Role;
import com.p1nova.erp.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LeaveServiceImpl implements LeaveService {

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private LeaveRepository leaveRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public LeaveResponseDTO applyLeave(
            LeaveRequestDTO request) {

        User user = getCurrentUser();

        if (user.getRole() == Role.CEO) {
            throw new AccessDeniedException(
                    "CEO does not need to apply for leave");
        }

        if (user.getRole() == Role.EMPLOYEE) {

            if (user.getEmployee() == null
                    || !user.getEmployee()
                    .getId()
                    .equals(request.getEmployeeId())) {

                throw new AccessDeniedException(
                        "Employees can apply leave only for themselves");
            }

        } else if (user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null) {
                throw new AccessDeniedException(
                        "Team Lead profile not linked");
            }

            boolean ownEmployee =
                    user.getEmployee()
                            .getId()
                            .equals(request.getEmployeeId());

            boolean employeeUser =
                    userRepository
                            .findByEmployeeId(
                                    request.getEmployeeId())
                            .map(existingUser ->
                                    existingUser.getRole()
                                            == Role.EMPLOYEE)
                            .orElse(false);

            if (!ownEmployee && !employeeUser) {

                throw new AccessDeniedException(
                        "Team Lead can apply leave only for self or employees");
            }

        } else if (user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Access denied");
        }

        Employee employee =
                employeeRepository
                        .findById(request.getEmployeeId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"));

        if (request.getStartDate()
                .isAfter(request.getEndDate())) {

            throw new BadRequestException(
                    "Start date cannot be after end date");
        }

        if (request.getStartDate()
                .isBefore(java.time.LocalDate.now())) {

            throw new BadRequestException(
                    "Leave cannot be applied for a past date");
        }

        boolean overlappingLeave =
                leaveRepository
                        .existsByEmployeeIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                                request.getEmployeeId(),
                                request.getEndDate(),
                                request.getStartDate());

        if (overlappingLeave) {

            throw new BadRequestException(
                    "Leave dates overlap with an existing leave");
        }

        Leave leave = new Leave();

        leave.setEmployee(employee);
        leave.setLeaveType(request.getLeaveType());
        leave.setStartDate(request.getStartDate());
        leave.setEndDate(request.getEndDate());
        leave.setReason(request.getReason());
        leave.setStatus(LeaveStatus.PENDING);
        leave.setAppliedAt(LocalDateTime.now());

        Leave saved =
                leaveRepository.save(leave);

        auditLogService.createAuditLog(
                "SYSTEM",
                "CREATE",
                "LEAVE",
                "Leave",
                saved.getId(),
                "Leave applied by employee: "
                        + saved.getEmployee().getName()
        );

        return convertToResponse(saved);
    }

    @Override
    public List<LeaveResponseDTO> getAllLeaves() {

        User user = getCurrentUser();

        List<Leave> leaves =
                leaveRepository.findAll();

        if (user.getRole() == Role.EMPLOYEE) {

            if (user.getEmployee() == null) {
                throw new AccessDeniedException(
                        "Employee profile not linked");
            }

            Long ownEmployeeId =
                    user.getEmployee().getId();

            return leaves.stream()
                    .filter(leave ->
                            leave.getEmployee()
                                    .getId()
                                    .equals(ownEmployeeId))
                    .map(this::convertToResponse)
                    .toList();
        }

        if (user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null) {
                throw new AccessDeniedException(
                        "Team Lead profile not linked");
            }

            Long ownEmployeeId =
                    user.getEmployee().getId();

            return leaves.stream()
                    .filter(leave ->
                            leave.getEmployee()
                                    .getId()
                                    .equals(ownEmployeeId)
                                    || userRepository
                                    .findByEmployeeId(
                                            leave.getEmployee()
                                                    .getId())
                                    .map(existingUser ->
                                            existingUser.getRole()
                                                    == Role.EMPLOYEE)
                                    .orElse(false))
                    .map(this::convertToResponse)
                    .toList();
        }

        if (user.getRole() == Role.CEO
                || user.getRole() == Role.MANAGER
                || user.getRole() == Role.HR) {

            return leaves.stream()
                    .map(this::convertToResponse)
                    .toList();
        }

        throw new AccessDeniedException(
                "Access denied");
    }

    @Override
    public LeaveResponseDTO getLeaveById(Long id) {

        User user = getCurrentUser();

        Leave leave =
                leaveRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Leave not found"));

        Long employeeId =
                leave.getEmployee().getId();

        if (user.getRole() == Role.EMPLOYEE) {

            if (user.getEmployee() == null
                    || !user.getEmployee()
                    .getId()
                    .equals(employeeId)) {

                throw new AccessDeniedException(
                        "Employees can access only their own leaves");
            }

        } else if (user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null) {
                throw new AccessDeniedException(
                        "Team Lead profile not linked");
            }

            boolean ownEmployee =
                    user.getEmployee()
                            .getId()
                            .equals(employeeId);

            boolean employeeUser =
                    userRepository
                            .findByEmployeeId(employeeId)
                            .map(existingUser ->
                                    existingUser.getRole()
                                            == Role.EMPLOYEE)
                            .orElse(false);

            if (!ownEmployee && !employeeUser) {

                throw new AccessDeniedException(
                        "Team Lead can access only own or employee leaves");
            }

        } else if (user.getRole() != Role.CEO
                && user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Access denied");
        }

        return convertToResponse(leave);
    }

    @Override
    public List<LeaveResponseDTO> getEmployeeLeaves(
            Long employeeId) {

        User user = getCurrentUser();

        if (user.getRole() == Role.EMPLOYEE) {

            if (user.getEmployee() == null
                    || !user.getEmployee()
                    .getId()
                    .equals(employeeId)) {

                throw new AccessDeniedException(
                        "Employees can access only their own leaves");
            }

        } else if (user.getRole() == Role.TEAM_LEAD) {

            if (user.getEmployee() == null) {
                throw new AccessDeniedException(
                        "Team Lead profile not linked");
            }

            boolean ownEmployee =
                    user.getEmployee()
                            .getId()
                            .equals(employeeId);

            boolean employeeUser =
                    userRepository
                            .findByEmployeeId(employeeId)
                            .map(existingUser ->
                                    existingUser.getRole()
                                            == Role.EMPLOYEE)
                            .orElse(false);

            if (!ownEmployee && !employeeUser) {

                throw new AccessDeniedException(
                        "Team Lead can access only own or employee leaves");
            }

        } else if (user.getRole() == Role.CEO
                || user.getRole() == Role.MANAGER
                || user.getRole() == Role.HR) {

            employeeRepository.findById(employeeId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Employee not found"));

        } else {

            throw new AccessDeniedException(
                    "Access denied");
        }

        return leaveRepository
                .findByEmployeeId(employeeId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    @Override
    public LeaveResponseDTO approveLeave(Long id) {

        User user = getCurrentUser();

        if (user.getRole() != Role.CEO
                && user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Only CEO, Manager or HR can approve leave");
        }

        Leave leave =
                leaveRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Leave not found"));

        if (leave.getStatus() != LeaveStatus.PENDING) {

            throw new BadRequestException(
                    "Only pending leave can be approved");
        }

        boolean approvedLeaveOverlap =
                leaveRepository
                        .existsByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                                leave.getEmployee().getId(),
                                LeaveStatus.APPROVED,
                                leave.getEndDate(),
                                leave.getStartDate()
                        );

        if (approvedLeaveOverlap) {

            throw new BadRequestException(
                    "Leave dates overlap with an already approved leave");
        }

        leave.setStatus(LeaveStatus.APPROVED);

        Leave saved =
                leaveRepository.save(leave);

        auditLogService.createAuditLog(
                "SYSTEM",
                "APPROVE",
                "LEAVE",
                "Leave",
                saved.getId(),
                "Leave approved for employee: "
                        + saved.getEmployee().getName()
        );

        notificationService.createNotification(
                saved.getEmployee().getId(),
                "Leave approved",
                "Your leave request has been approved."
        );

        return convertToResponse(saved);
    }

    @Override
    public LeaveResponseDTO rejectLeave(Long id) {

        User user = getCurrentUser();

        if (user.getRole() != Role.CEO
                && user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Only CEO, Manager or HR can reject leave");
        }

        Leave leave =
                leaveRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Leave not found"));

        if (leave.getStatus() != LeaveStatus.PENDING) {

            throw new BadRequestException(
                    "Only pending leave can be rejected");
        }

        leave.setStatus(LeaveStatus.REJECTED);

        Leave saved =
                leaveRepository.save(leave);

        auditLogService.createAuditLog(
                "SYSTEM",
                "REJECT",
                "LEAVE",
                "Leave",
                saved.getId(),
                "Leave rejected for employee: "
                        + saved.getEmployee().getName()
        );

        notificationService.createNotification(
                saved.getEmployee().getId(),
                "Leave Rejected",
                "Your leave request has been rejected."
        );

        return convertToResponse(saved);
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

    private LeaveResponseDTO convertToResponse(
            Leave leave) {

        return new LeaveResponseDTO(
                leave.getId(),
                leave.getEmployee().getId(),
                leave.getEmployee().getName(),
                leave.getLeaveType(),
                leave.getStartDate(),
                leave.getEndDate(),
                leave.getReason(),
                leave.getStatus(),
                leave.getAppliedAt()
        );
    }
}