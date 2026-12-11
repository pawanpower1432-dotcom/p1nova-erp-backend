package com.p1nova.erp.dto;

import com.p1nova.erp.enums.EmployeeStatus;
import com.p1nova.erp.enums.Gender;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponseDTO {

    private Long id;
    private String name;
    private String email;
    private String phone;
    private Gender gender;
    private Long departmentId;
    private String departmentName;
    private Long shiftId;
    private String shiftName;
    private String designation;
    private Double salary;
    private EmployeeStatus status;
    private String profilePhotoUrl;
    private LocalDate createdAt;

}