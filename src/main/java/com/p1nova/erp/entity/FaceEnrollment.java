package com.p1nova.erp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "face_enrollments",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "employee_id")
        }
)
public class FaceEnrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false, unique = true)
    private Employee employee;

    @Column(name = "provider", nullable = false)
    private String provider;

    @Column(name = "biometric_reference", nullable = false, unique = true)
    private String biometricReference;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "enrolled_at", nullable = false)
    private LocalDateTime enrolledAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public FaceEnrollment() {
    }
}