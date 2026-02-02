package com.pulse.repository.common;

import com.pulse.model.entity.common.UserTenantMap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserTenantMapRepository extends JpaRepository<UserTenantMap, Long> {
    boolean existsByTenantCodeAndUserId(String tenantCode, Long userId);
}
