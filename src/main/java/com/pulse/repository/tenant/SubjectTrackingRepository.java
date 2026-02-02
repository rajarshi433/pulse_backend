package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.SubjectTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubjectTrackingRepository extends JpaRepository<SubjectTracking, Long> {
}
