package com.p1nova.erp.entity;

import com.p1nova.erp.enums.PayrollStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(
        name = "payroll",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"employee_id", "payroll_month"}
                )
        }
)
public class Payroll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "payroll_month", nullable = false)
    private LocalDate payrollMonth;

    @Column(nullable = false)
    private Double monthlySalary;

    @Column(nullable = false)
    private Integer workingDays;

    @Column(nullable = false)
    private Integer paidDays;

    @Column(nullable = false)
    private Integer unpaidDays;

    @Column(nullable = false)
    private Double perDaySalary;

    @Column(nullable = false)
    private Double deductions;

    @Column(nullable = false)
    private Double netSalary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayrollStatus status;

    public Payroll() {
    }

}