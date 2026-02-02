package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.SubjectProperty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubjectPropertyRepository extends JpaRepository<SubjectProperty, Long> {
}
