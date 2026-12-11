package com.p1nova.erp.controller.demo;

import com.p1nova.erp.dto.demo.DemoTeamDTO;
import com.p1nova.erp.service.demo.DemoTeamService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/demo/teams")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasRole('DEMO_VIEWER')")
public class DemoTeamController {

    private final DemoTeamService demoTeamService;

    public DemoTeamController(DemoTeamService demoTeamService) {
        this.demoTeamService = demoTeamService;
    }

    @GetMapping
    public List<DemoTeamDTO> getAllTeams() {
        return demoTeamService.getAllTeams();
    }

    @GetMapping("/{teamId}")
    public DemoTeamDTO getTeamById(
            @PathVariable Long teamId) {

        return demoTeamService.getTeamById(teamId);
    }
}