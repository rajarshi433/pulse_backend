package com.pulse.repository.common;

import com.pulse.constants.queries.SessionQueries;
import com.pulse.model.entity.common.UserSession;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Modifying
    @Query(
            value = SessionQueries.REVOKE_SESSION,
            nativeQuery = true
    )
    void revokeSession(@Param("sessionId") Long sessionId);

    Optional<UserSession> findById(Long sessionId);

    @Query("""
        SELECT us
        FROM UserSession us
        JOIN FETCH us.user
        WHERE us.id = :id
    """)
    Optional<UserSession> findByIdWithUser(@Param("id") Long id);
}
