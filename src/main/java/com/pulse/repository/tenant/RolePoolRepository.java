package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.RolePool;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RolePoolRepository extends JpaRepository<RolePool, Long> {
}
