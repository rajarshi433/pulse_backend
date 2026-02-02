package com.pulse.controller.tenant;

import com.pulse.model.dto.request.CreateTenantRequest;
import com.pulse.service.tenant.impl.TenantServiceImpl;
import com.pulse.util.LoggerUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/provision/tenant")
public class TenantProvisioningController {

    private final TenantServiceImpl tenantServiceImpl;

    public TenantProvisioningController(TenantServiceImpl tenantServiceImpl) {
        this.tenantServiceImpl = tenantServiceImpl;
    }

    @PostMapping
    public ResponseEntity<String> createTenant(@RequestBody CreateTenantRequest request) {

        String tenantCode = request.getTenantCode();
        String tenantName = request.getTenantName();
        LoggerUtil.info(TenantProvisioningController.class, "Inside TenantProvisioningController with tenant code: " +
                "{}", tenantCode);

        return tenantServiceImpl.createTenant(tenantCode, tenantName);
    }
}
