package com.p1nova.erp.service;

import com.p1nova.erp.dto.TeamResponseDTO;

import java.util.List;

public interface TeamService {

    TeamResponseDTO createTeam(
            String teamName,
            Long teamLeadId
    );

    List<TeamResponseDTO> getAllTeams();

    TeamResponseDTO getTeamById(Long teamId);

    TeamResponseDTO getMyTeam();

    void addMember(
            Long teamId,
            Long employeeId
    );

    void removeMember(
            Long teamId,
            Long employeeId
    );
}