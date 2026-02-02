package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.TenantMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TenantMasterRepository extends JpaRepository<TenantMaster, Long> {
}
