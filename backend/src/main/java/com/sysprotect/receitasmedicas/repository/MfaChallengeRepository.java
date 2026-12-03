package com.sysprotect.receitasmedicas.repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;

import com.sysprotect.receitasmedicas.model.MfaChallenge;

import jakarta.persistence.LockModeType;

public interface MfaChallengeRepository extends JpaRepository<MfaChallenge, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select challenge from MfaChallenge challenge
            join fetch challenge.user
            where challenge.tokenHash = :tokenHash
              and challenge.expiresAt > :now
              and challenge.failedAttempts < :maxAttempts
            """)
    Optional<MfaChallenge> findValidForUpdate(
            @Param("tokenHash") String tokenHash,
            @Param("now") Instant now,
            @Param("maxAttempts") int maxAttempts);

    @Modifying
    @Query("delete from MfaChallenge challenge where challenge.user.id = :userId")
    void deleteAllForUser(@Param("userId") UUID userId);

    @Modifying
    @Query("delete from MfaChallenge challenge where challenge.expiresAt <= :now")
    void deleteExpired(@Param("now") Instant now);
}
