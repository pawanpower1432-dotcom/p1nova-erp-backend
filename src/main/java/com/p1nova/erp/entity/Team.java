package com.p1nova.erp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "teams")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String teamName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "team_lead_id",
            nullable = false
    )
    private Employee teamLead;

    @OneToMany(mappedBy = "team")
    private List<TeamMember> members =
            new ArrayList<>();

    public Team() {
    }
}