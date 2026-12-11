package com.p1nova.erp.dto;

import com.p1nova.erp.entity.FaceEnrollment;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FaceEnrollmentResponseDTO {

    private Long id;
    private Long employeeId;
    private String provider;
    private Boolean active;
    private LocalDateTime enrolledAt;
    private LocalDateTime updatedAt;

    public static FaceEnrollmentResponseDTO fromEntity(
            FaceEnrollment enrollment) {

        return new FaceEnrollmentResponseDTO(
                enrollment.getId(),
                enrollment.getEmployee().getId(),
                enrollment.getProvider(),
                enrollment.getActive(),
                enrollment.getEnrolledAt(),
                enrollment.getUpdatedAt()
        );
    }
}