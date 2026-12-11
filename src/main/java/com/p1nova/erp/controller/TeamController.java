package com.p1nova.erp.controller;

import com.p1nova.erp.dto.TeamResponseDTO;
import com.p1nova.erp.service.TeamService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@SecurityRequirement(name = "BearerAuth")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    public TeamResponseDTO createTeam(
            @RequestParam String teamName,
            @RequestParam Long teamLeadId) {

        return teamService.createTeam(
                teamName,
                teamLeadId
        );
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CEO','MANAGER','HR')")
    public List<TeamResponseDTO> getAllTeams() {

        return teamService.getAllTeams();
    }

    @GetMapping("/my-team")
    @PreAuthorize("hasRole('TEAM_LEAD')")
    public TeamResponseDTO getMyTeam() {

        return teamService.getMyTeam();
    }

    @GetMapping("/{teamId}")
    @PreAuthorize(
            "hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD')")
    public TeamResponseDTO getTeamById(
            @PathVariable Long teamId) {

        return teamService.getTeamById(
                teamId
        );
    }

    @PostMapping("/{teamId}/members/{employeeId}")
    @PreAuthorize(
            "hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD')")
    public String addMember(
            @PathVariable Long teamId,
            @PathVariable Long employeeId) {

        teamService.addMember(
                teamId,
                employeeId
        );

        return "Employee added to team successfully";
    }

    @DeleteMapping("/{teamId}/members/{employeeId}")
    @PreAuthorize(
            "hasAnyRole('CEO','MANAGER','HR','TEAM_LEAD')")
    public String removeMember(
            @PathVariable Long teamId,
            @PathVariable Long employeeId) {

        teamService.removeMember(
                teamId,
                employeeId
        );

        return "Employee removed from team successfully";
    }
}