package com.pulse.repository.tenant;

import com.pulse.constants.queries.TenantQueries;
import com.pulse.model.entity.tenant.UserRoleMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRoleMapRepository extends JpaRepository<UserRoleMap, Long> {
    List<UserRoleMap> findByTenantUserId(Long tenantUserId);

    @Query(nativeQuery = true, value = TenantQueries.GET_ROLES_BY_TENANT_USER_ID)
    List<Long> getAllRoleIdsByTenantUserId(@Param("tenantUserId") Long tenantUserId);

    @Query(nativeQuery = true, value = TenantQueries.GET_ROLES_BY_GLOBAL_USER_ID)
    List<UserRoleMap> getUserRolesByGlobalUserId(@Param("globalUserId") Long globalUserId);
}
