package com.p1nova.erp.entity;

import com.p1nova.erp.enums.AttendanceStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(
        name = "attendance",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"employee_id", "attendance_date"}
                )
        }
)
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "check_in")
    private LocalDateTime checkIn;

    @Column(name = "check_out")
    private LocalDateTime checkOut;

    @Column(name = "working_hours")
    private Double workingHours;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttendanceStatus status = AttendanceStatus.PRESENT;

    // Late attendance tracking
    @Column(nullable = false)
    private Boolean late = false;

    @Column(name = "late_minutes")
    private Integer lateMinutes = 0;

    // 4th late review tracking
    @Column(name = "late_review_required", nullable = false)
    private Boolean lateReviewRequired = false;

    @Column(name = "late_reviewed", nullable = false)
    private Boolean lateReviewed = false;

    public Attendance() {
    }
}