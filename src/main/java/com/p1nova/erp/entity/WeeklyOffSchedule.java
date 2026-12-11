package com.p1nova.erp.entity;

import com.p1nova.erp.enums.WeekOffDay;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "weekly_off_schedule",
uniqueConstraints = {@UniqueConstraint(columnNames = {
        "employee_id",
        "week_start_date"
})})
public class WeeklyOffSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(nullable = false)
    private LocalDate weekStartDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WeekOffDay weekOffDay;

    public WeeklyOffSchedule() {
    }

}