package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.SubjectParameter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubjectParameterRepository extends JpaRepository<SubjectParameter, Long> {
}
