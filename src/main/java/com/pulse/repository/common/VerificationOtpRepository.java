package com.pulse.repository.common;

import com.pulse.model.entity.common.VerificationOTP;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface VerificationOtpRepository extends JpaRepository<VerificationOTP, Long> {

    @Query(
            """
            SELECT COUNT(o) FROM VerificationOTP o
            WHERE o.email = :email
            AND o.used = FALSE
            AND o.expiresAt > :now
            """
    )
    long countActiveOtps(String email, Instant now);

    @Query(
            """
            SELECT o FROM VerificationOTP o
            WHERE o.email = :email
            AND o.purpose = :purpose
            AND o.used = FALSE
            AND o.expiresAt > :now
            ORDER BY o.createdAt DESC
            """
    )
    List<VerificationOTP> findValidOtp(String email, String purpose, Instant now, Pageable pageable);
}
