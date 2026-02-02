package com.pulse.service.tenant.user.impl;

import com.pulse.api.ApiResponse;
import com.pulse.model.entity.tenant.TenantUser;
import com.pulse.repository.tenant.TenantUserRepository;
import com.pulse.service.tenant.user.TenantUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TenantUserServiceImpl implements TenantUserService {

    private final TenantUserRepository tenantUserRepository;

    public TenantUserServiceImpl(TenantUserRepository tenantUserRepository) {
        this.tenantUserRepository = tenantUserRepository;
    }

    @Override
    public ResponseEntity<ApiResponse<?>> getAllTenantUserDetails() {
        List<TenantUser> tenantUserList = tenantUserRepository.getAllTenantUserDetails();

        return new ResponseEntity<>(
                new ApiResponse<>(
                        "Success",
                        tenantUserList
                ),
                HttpStatus.OK
        );
    }
}
