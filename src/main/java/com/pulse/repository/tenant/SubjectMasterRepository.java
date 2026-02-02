package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.SubjectMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubjectMasterRepository extends JpaRepository<SubjectMaster, Long> {
}
