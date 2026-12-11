package com.p1nova.erp.dto;

import com.p1nova.erp.enums.WeekOffDay;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@SuppressWarnings("unused")
public class WeeklyOffResponseDTO {

    private Long id;
    private Long employeeId;
    private String employeeName;
    private LocalDate weekStartDate;
    private WeekOffDay weekOffDay;

    public WeeklyOffResponseDTO() {
    }

    public WeeklyOffResponseDTO(
            Long id,
            Long employeeId,
            String employeeName,
            LocalDate weekStartDate,
            WeekOffDay weekOffDay) {

        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.weekStartDate = weekStartDate;
        this.weekOffDay = weekOffDay;
    }

}