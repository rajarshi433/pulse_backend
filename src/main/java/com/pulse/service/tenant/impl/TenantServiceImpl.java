package com.pulse.service.tenant.impl;

import com.pulse.service.common.TenantProvisioningService;
import com.pulse.service.tenant.TenantService;
import com.pulse.util.LoggerUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

@Service
public class TenantServiceImpl implements TenantService {

    private final TenantProvisioningService tenantProvisioningService;

    public TenantServiceImpl(TenantProvisioningService tenantProvisioningService) {
        this.tenantProvisioningService = tenantProvisioningService;
    }

    @Transactional
    public ResponseEntity<String> createTenant(String tenantCode, String tenantName) {

        LoggerUtil.info(TenantServiceImpl.class, "Before calling tenantProvisioningService");
        tenantProvisioningService.provisionTenant(tenantCode, tenantName);
        LoggerUtil.info(TenantServiceImpl.class, "After calling tenantProvisioningService");

        return new ResponseEntity<>(HttpStatus.CREATED);
    }
}