package com.p1nova.erp.dto.demo;

import java.util.List;

public record DemoTeamDTO(
        Long id,
        String teamName,
        Long teamLeadId,
        String teamLeadName,
        String departmentName,
        Integer memberCount,
        List<String> members,
        String status
) {}