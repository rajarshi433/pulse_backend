package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.UserTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserTrackingRepository extends JpaRepository<UserTracking, Long> {
}
