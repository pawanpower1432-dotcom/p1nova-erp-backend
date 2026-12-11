package com.p1nova.erp.service.impl;

import com.p1nova.erp.dto.TeamMemberResponseDTO;
import com.p1nova.erp.dto.TeamResponseDTO;
import com.p1nova.erp.entity.Employee;
import com.p1nova.erp.entity.Team;
import com.p1nova.erp.entity.TeamMember;
import com.p1nova.erp.entity.User;
import com.p1nova.erp.enums.EmployeeStatus;
import com.p1nova.erp.enums.Role;
import com.p1nova.erp.exception.BadRequestException;
import com.p1nova.erp.exception.ResourceNotFoundException;
import com.p1nova.erp.repository.EmployeeRepository;
import com.p1nova.erp.repository.TeamMemberRepository;
import com.p1nova.erp.repository.TeamRepository;
import com.p1nova.erp.repository.UserRepository;
import com.p1nova.erp.service.TeamService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TeamServiceImpl implements TeamService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamMemberRepository teamMemberRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public TeamResponseDTO createTeam(
            String teamName,
            Long teamLeadId) {

        User currentUser = getCurrentUser();

        validateManagementRole(currentUser);

        if (teamName == null || teamName.isBlank()) {
            throw new BadRequestException(
                    "Team name is required");
        }

        String normalizedTeamName = teamName.trim();

        if (teamRepository
                .findByTeamName(normalizedTeamName)
                .isPresent()) {

            throw new BadRequestException(
                    "Team name already exists");
        }

        if (teamLeadId == null) {
            throw new BadRequestException(
                    "Team Lead is required");
        }

        Employee teamLead =
                employeeRepository.findById(teamLeadId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Team Lead employee not found"));

        if (teamLead.getStatus() != EmployeeStatus.ACTIVE) {
            throw new BadRequestException(
                    "Inactive employee cannot be assigned as Team Lead");
        }

        User teamLeadUser =
                userRepository
                        .findByEmployeeId(teamLeadId)
                        .orElseThrow(() ->
                                new BadRequestException(
                                        "Team Lead does not have a user account"));

        if (teamLeadUser.getRole() != Role.TEAM_LEAD) {
            throw new BadRequestException(
                    "Selected employee is not a Team Lead");
        }

        if (teamRepository
                .findByTeamLeadId(teamLeadId)
                .isPresent()) {

            throw new BadRequestException(
                    "This Team Lead is already assigned to a team");
        }

        Team team = new Team();

        team.setTeamName(normalizedTeamName);
        team.setTeamLead(teamLead);

        Team savedTeam =
                teamRepository.save(team);

        return mapToResponse(savedTeam);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamResponseDTO> getAllTeams() {

        User currentUser = getCurrentUser();

        validateManagementRole(currentUser);

        return teamRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponseDTO getTeamById(Long teamId) {

        User currentUser = getCurrentUser();

        Team team =
                teamRepository.findById(teamId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Team not found"));

        if (currentUser.getRole() == Role.TEAM_LEAD) {

            validateTeamLeadAccess(
                    currentUser,
                    team
            );

        } else if (currentUser.getRole() == Role.EMPLOYEE) {

            throw new AccessDeniedException(
                    "Employees cannot access team details");

        } else {

            validateManagementRole(currentUser);
        }

        return mapToResponse(team);
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponseDTO getMyTeam() {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.TEAM_LEAD) {
            throw new AccessDeniedException(
                    "Only Team Leads can access their team");
        }

        Employee teamLead =
                currentUser.getEmployee();

        if (teamLead == null) {
            throw new AccessDeniedException(
                    "Team Lead profile not linked");
        }

        Team team =
                teamRepository
                        .findByTeamLeadId(teamLead.getId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "No team assigned to this Team Lead"));

        return mapToResponse(team);
    }

    @Override
    public void addMember(
            Long teamId,
            Long employeeId) {

        User currentUser = getCurrentUser();

        Team team =
                teamRepository.findById(teamId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Team not found"));

        validateTeamManagementAccess(
                currentUser,
                team
        );

        Employee employee =
                employeeRepository.findById(employeeId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee not found"));

        if (employee.getStatus() != EmployeeStatus.ACTIVE) {
            throw new BadRequestException(
                    "Inactive employee cannot be added to a team");
        }

        if (employee.getId()
                .equals(team.getTeamLead().getId())) {

            throw new BadRequestException(
                    "Team Lead cannot be added as a team member");
        }

        if (teamMemberRepository
                .existsByTeamIdAndEmployeeId(
                        teamId,
                        employeeId)) {

            throw new BadRequestException(
                    "Employee is already a member of this team");
        }

        TeamMember teamMember = new TeamMember();

        teamMember.setTeam(team);
        teamMember.setEmployee(employee);

        teamMemberRepository.save(teamMember);
    }

    @Override
    public void removeMember(
            Long teamId,
            Long employeeId) {

        User currentUser = getCurrentUser();

        Team team =
                teamRepository.findById(teamId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Team not found"));

        validateTeamManagementAccess(
                currentUser,
                team
        );

        TeamMember teamMember =
                teamMemberRepository
                        .findByTeamId(teamId)
                        .stream()
                        .filter(member ->
                                member.getEmployee()
                                        .getId()
                                        .equals(employeeId))
                        .findFirst()
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Employee is not a member of this team"));

        teamMemberRepository.delete(teamMember);
    }

    private TeamResponseDTO mapToResponse(
            Team team) {

        List<TeamMemberResponseDTO> members =
                teamMemberRepository
                        .findByTeamId(team.getId())
                        .stream()
                        .map(this::mapMemberToResponse)
                        .toList();

        return new TeamResponseDTO(
                team.getId(),
                team.getTeamName(),
                team.getTeamLead().getId(),
                team.getTeamLead().getName(),
                members
        );
    }

    private TeamMemberResponseDTO mapMemberToResponse(
            TeamMember teamMember) {

        Employee employee =
                teamMember.getEmployee();

        String departmentName = null;

        if (employee.getDepartment() != null) {
            departmentName =
                    employee.getDepartment()
                            .getDepartmentName();
        }

        String status = null;

        if (employee.getStatus() != null) {
            status = employee.getStatus().name();
        }

        return new TeamMemberResponseDTO(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDesignation(),
                departmentName,
                status
        );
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
                .findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"));
    }

    private void validateManagementRole(
            User user) {

        if (user.getRole() != Role.CEO
                && user.getRole() != Role.MANAGER
                && user.getRole() != Role.HR) {

            throw new AccessDeniedException(
                    "Only CEO, Manager or HR can manage teams");
        }
    }

    private void validateTeamManagementAccess(
            User user,
            Team team) {

        if (user.getRole() == Role.CEO
                || user.getRole() == Role.MANAGER
                || user.getRole() == Role.HR) {
            return;
        }

        if (user.getRole() == Role.TEAM_LEAD) {

            validateTeamLeadAccess(
                    user,
                    team
            );

            return;
        }

        throw new AccessDeniedException(
                "You do not have permission to manage this team");
    }

    private void validateTeamLeadAccess(
            User user,
            Team team) {

        if (user.getEmployee() == null) {

            throw new AccessDeniedException(
                    "Team Lead profile not linked");
        }

        if (team.getTeamLead() == null
                || !team.getTeamLead()
                .getId()
                .equals(user.getEmployee().getId())) {

            throw new AccessDeniedException(
                    "You can access only your own team");
        }
    }
}