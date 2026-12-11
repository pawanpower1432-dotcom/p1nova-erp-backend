package com.p1nova.erp.repository;

import com.p1nova.erp.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeamMemberRepository
        extends JpaRepository<TeamMember, Long> {

    List<TeamMember> findByTeamId(Long teamId);

    List<TeamMember> findByEmployeeId(Long employeeId);

    boolean existsByTeamIdAndEmployeeId(
            Long teamId,
            Long employeeId
    );
}