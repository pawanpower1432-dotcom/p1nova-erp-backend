package com.p1nova.erp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TeamMemberResponseDTO {

    private Long employeeId;
    private String employeeName;
    private String email;
    private String designation;
    private String departmentName;
    private String status;
}