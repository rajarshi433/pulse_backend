package com.pulse.service.tenant.user;

import com.pulse.api.ApiResponse;
import org.springframework.http.ResponseEntity;

public interface TenantUserService {
    ResponseEntity<ApiResponse<?>> getAllTenantUserDetails();
}
