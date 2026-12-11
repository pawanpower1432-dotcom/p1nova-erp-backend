package com.p1nova.erp.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class DepartmentResponseDTO {

    private Long id;
    private String departmentName;
    private String departmentCode;

    public DepartmentResponseDTO() {
    }

}