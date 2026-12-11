package com.p1nova.erp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import com.p1nova.erp.enums.Gender;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class EmployeeRequestDTO {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message ="Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
    private String phone;

    private Gender gender;

    @NotNull(message = "Department is required")
    private Long departmentId;

    @NotNull(message = "Shift is required")
    private Long shiftId;

    @NotBlank(message = "Designation is required")
    private String designation;

    @NotNull(message = "Salary is required")
    private Double salary;

    public EmployeeRequestDTO() {
    }

}