package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.SubjectParameterValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubjectParameterValueRepository extends JpaRepository<SubjectParameterValue, Long> {
}
