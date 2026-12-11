package com.p1nova.erp.service.demo;

import com.p1nova.erp.dto.demo.DemoTeamDTO;

import java.util.List;

public interface DemoTeamService {

    List<DemoTeamDTO> getAllTeams();

    DemoTeamDTO getTeamById(Long teamId);
}