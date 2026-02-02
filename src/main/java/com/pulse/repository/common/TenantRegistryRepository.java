package com.pulse.repository.common;

import com.pulse.constants.enums.TenantProvisioningStatus;
import com.pulse.model.entity.common.TenantRegistry;
import com.pulse.model.entity.tenant.TenantMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TenantRegistryRepository extends JpaRepository<TenantRegistry, Long> {
    Optional<TenantRegistry> findByTenantCodeAndStatus(String tenantCode, TenantProvisioningStatus status);
    Optional<TenantRegistry> findByJoinCodeAndStatus(String joinCode, TenantProvisioningStatus status);
    Optional<TenantRegistry> findByJoinCode(String joinCode);
    Optional<TenantRegistry> findByTenantSchema(String schema);
}
