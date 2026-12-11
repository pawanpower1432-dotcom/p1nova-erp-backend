package com.p1nova.erp.entity;

import com.p1nova.erp.enums.HolidayType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(
        name = "holidays",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "holiday_date")
        }
)
public class Holiday {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Holiday name is required")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Holiday date is required")
    @Column(name = "holiday_date", nullable = false)
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private HolidayType type;

    @Column(length = 500)
    private String description;

    public Holiday() {
    }

}