package com.pulse.repository.common;

import com.pulse.constants.queries.SessionQueries;
import com.pulse.model.entity.common.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByRtId(UUID rtId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Modifying
    @Query(
            value = SessionQueries.CONSUME_REFRESH_TOKEN,
            nativeQuery = true
    )
    void consumeAllTokensBySession(
            @Param("consumedAt")Instant consumedAt,
            @Param("replacedBy") Long prevTokenId,
            @Param("sessionId") Long sessionId
    );

//    @Lock(LockModeType.PESSIMISTIC_WRITE)
//    @Modifying
//    @Query("""
//            UPDATE RefreshToken rt
//            SET rt.consumedAt = :consumedAt,
//                rt.replacedBy = :replacedBy
//            WHERE rt.id = :tokenId
//            """
//    )
//    void consumeTokenById(
//            @Param("consumedAt")Instant consumedAt,
//            @Param("replacedBy") Long prevTokenId,
//            @Param("tokenId") Long tokenId
//    );
    
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query(
            """
            SELECT rt FROM RefreshToken rt
            WHERE rt.id = :tokenId
            """
    )
    Optional<RefreshToken> findByRtIdForUpdate(@Param("tokenId") Long tokenId);
}
