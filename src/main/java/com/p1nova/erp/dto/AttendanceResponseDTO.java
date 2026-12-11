package com.p1nova.erp.dto;

import com.p1nova.erp.enums.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponseDTO {

    private Long id;
    private Long employeeId;
    private LocalDate attendanceDate;
    private LocalDateTime checkIn;
    private LocalDateTime checkOut;
    private Double workingHours;
    private AttendanceStatus status;

    // Late attendance details
    private Boolean late;
    private Integer lateMinutes;

    // Late review details
    private Boolean lateReviewRequired;
    private Boolean lateReviewed;
}