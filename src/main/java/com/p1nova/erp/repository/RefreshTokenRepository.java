package com.p1nova.erp.repository;

import com.p1nova.erp.entity.RefreshToken;
import com.p1nova.erp.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    // Find token using SHA-256 hash
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    // Find token with database write lock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT rt
            FROM RefreshToken rt
            WHERE rt.tokenHash = :tokenHash
            """)
    Optional<RefreshToken> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );

    // Find all tokens belonging to a user
    List<RefreshToken> findAllByUser(User user);

    // Find active, non-expired tokens belonging to a user
    List<RefreshToken> findAllByUserAndRevokedAtIsNullAndExpiresAtAfter(
            User user,
            LocalDateTime currentTime
    );

    // Revoke all active tokens of a user
    @Modifying
    @Query("""
            UPDATE RefreshToken rt
            SET rt.revokedAt = :revokedAt
            WHERE rt.user.id = :userId
              AND rt.revokedAt IS NULL
            """)
    int revokeAllByUserId(
            @Param("userId") Long userId,
            @Param("revokedAt") LocalDateTime revokedAt
    );

    // Delete expired tokens
    @Modifying
    @Query("""
            DELETE FROM RefreshToken rt
            WHERE rt.expiresAt < :currentTime
            """)
    int deleteExpiredTokens(
            @Param("currentTime") LocalDateTime currentTime
    );
}