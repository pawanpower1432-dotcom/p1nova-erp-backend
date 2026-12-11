package com.p1nova.erp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeamResponseDTO {

    private Long id;
    private String teamName;

    private Long teamLeadId;
    private String teamLeadName;

    private List<TeamMemberResponseDTO> members;
}