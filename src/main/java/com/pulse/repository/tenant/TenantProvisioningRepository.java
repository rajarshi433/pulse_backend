package com.pulse.repository.tenant;

import com.pulse.constants.queries.TenantQueries;
import com.pulse.model.entity.common.TenantRegistry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface TenantProvisioningRepository extends JpaRepository<TenantRegistry, Long> {
    boolean existsByTenantCodeAndStatusIn(String tenantCode, Collection<String> statuses);
    Optional<TenantRegistry> findByTenantCode(String tenantCode);
    Optional<TenantRegistry> findTenantSchemaByTenantCode(String tenantCode);

    @Modifying
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Query(
            value = TenantQueries.UPDATE_TENANT_REGISTRY_STATUS,
            nativeQuery = true
    )
    int updateTenantRegistryStatus(
            @Param("currStatus") String currentStatus,
            @Param("errorMessage") String errorMessage,
            @Param("tenantCode") String tenantCode,
            @Param("prevStatus") String previousStatus
    );
}
