package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.EventCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventCodeRepository extends JpaRepository<EventCode, Long> {
}
