package com.pulse.security.service;

import com.pulse.repository.tenant.TenantUserRepository;
import org.springframework.stereotype.Service;

@Service
public class TenantMembershipService {

    private final TenantUserRepository tenantUserRepository;

    public TenantMembershipService(TenantUserRepository tenantUserRepository) {
        this.tenantUserRepository = tenantUserRepository;
    }

    public boolean isUserMemberOfTenant(Long userId) {
        return tenantUserRepository.existsByUserId(userId);
    }
}
