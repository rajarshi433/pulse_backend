package com.pulse.controller.tenant.user;

import com.pulse.api.ApiResponse;
import com.pulse.service.tenant.user.TenantUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tenant/user")
public class TenantUserController {

    private final TenantUserService tenantUserService;

    public TenantUserController(TenantUserService tenantUserService) {
        this.tenantUserService = tenantUserService;
    }

    @GetMapping("/getAllDetails")
    ResponseEntity<ApiResponse<?>> getAllTenantUserDetails() {
        return tenantUserService.getAllTenantUserDetails();
    }
}
