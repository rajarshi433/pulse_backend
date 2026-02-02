package com.pulse.service.tenant;

import org.springframework.http.ResponseEntity;

public interface TenantService {
    ResponseEntity<String> createTenant(String tenantCode, String tenantName);
}
