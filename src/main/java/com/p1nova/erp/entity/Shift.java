package com.p1nova.erp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@Entity
@Table(
        name = "shifts",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "name")
        }
)
public class Shift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(nullable = false)
    private Boolean active = true;

    public Shift() {
    }

    public Shift(
            String name,
            LocalTime startTime,
            LocalTime endTime
    ) {
        this.name = name;
        this.startTime = startTime;
        this.endTime = endTime;
        this.active = true;
    }
}