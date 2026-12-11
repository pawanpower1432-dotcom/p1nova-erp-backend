package com.p1nova.erp.repository;

import com.p1nova.erp.entity.DemoSession;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DemoSessionRepository extends JpaRepository<DemoSession, Long> {

    Optional<DemoSession> findByAccessTokenHashAndRevokedAtIsNullAndAccessExpiresAtAfter(
            String accessTokenHash,
            LocalDateTime now
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT ds
            FROM DemoSession ds
            WHERE ds.refreshTokenHash = :tokenHash
            """)
    Optional<DemoSession> findByRefreshTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );

    @Modifying
    @Query("""
            UPDATE DemoSession ds
            SET ds.revokedAt = :revokedAt
            WHERE ds.familyId = :familyId
            AND ds.revokedAt IS NULL
            """)
    int revokeAllByFamilyId(
            @Param("familyId") UUID familyId,
            @Param("revokedAt") LocalDateTime revokedAt
    );

    List<DemoSession> findByFamilyId(UUID familyId);
}