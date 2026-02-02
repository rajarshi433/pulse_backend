package com.pulse.service.tenant;

import com.pulse.model.entity.common.TenantRegistry;

public interface TenantRegistryService {
    String getTenantByJoinCode(String joinCode);
}
