package com.pulse.service.tenant.impl;

import com.pulse.constants.enums.TenantProvisioningStatus;
import com.pulse.model.entity.common.TenantRegistry;
import com.pulse.repository.common.TenantRegistryRepository;
import com.pulse.service.tenant.TenantRegistryService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TenantRegistryServiceImpl implements TenantRegistryService {

    private final TenantRegistryRepository tenantRegistryRepository;

    public TenantRegistryServiceImpl(TenantRegistryRepository tenantRegistryRepository) {
        this.tenantRegistryRepository = tenantRegistryRepository;
    }

    @Override
    public String getTenantByJoinCode(String joinCode) {

        TenantRegistry tenantRegistry = tenantRegistryRepository.findByJoinCode(joinCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "No tenant found"));

        if (!tenantRegistry.getStatus().equals(TenantProvisioningStatus.ACTIVE)) {
            throw new RuntimeException("Can't join inactive Tenant");
        }

        return tenantRegistry.getTenantCode();
    }
}
