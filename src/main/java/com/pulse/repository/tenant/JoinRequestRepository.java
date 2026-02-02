package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.JoinRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JoinRequestRepository extends JpaRepository<JoinRequest, Long> {
    long deleteByUserId(Long globalUserId);
    Optional<JoinRequest> findByUserId(Long globalUserId);
}
