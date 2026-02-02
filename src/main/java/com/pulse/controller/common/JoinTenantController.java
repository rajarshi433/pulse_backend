package com.pulse.controller.common;

import com.pulse.config.security.Secrets;
import com.pulse.api.ApiResponse;
import com.pulse.model.dto.request.AcceptJoinRequest;
import com.pulse.service.tenant.JoinTenantService;
import com.pulse.service.tenant.TenantRegistryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/invite")
public class JoinTenantController {

    private final JoinTenantService joinTenantService;
    private final TenantRegistryService tenantRegistryService;

    public JoinTenantController(JoinTenantService joinTenantService, TenantRegistryService tenantRegistryService) {
        this.joinTenantService = joinTenantService;
        this.tenantRegistryService = tenantRegistryService;
    }

    @GetMapping("/get-tenant-code")
    ResponseEntity<ApiResponse<String>> getTenantCodeByJoinCode(HttpServletRequest request) {
        String joinCode = request.getHeader(Secrets.JOIN_CODE_REQ_HEADER);

        if (joinCode == null || joinCode.isBlank()) {
            throw new IllegalArgumentException("Invalid request - No join code provided");
        }

        String tenantCode = tenantRegistryService.getTenantByJoinCode(joinCode);

        return new ResponseEntity<>(
                new ApiResponse<>(
                    "Success",
                        tenantCode
                ),
                HttpStatus.OK
        );
    }

    @PostMapping("/request")
    ResponseEntity<ApiResponse<?>> joinTenantRequest(HttpServletRequest request) {

        String joinCode = request.getHeader(Secrets.JOIN_CODE_REQ_HEADER);

        if (joinCode == null || joinCode.isBlank()) {
            throw new IllegalArgumentException("Invalid request - No join code provided");
        }

        return joinTenantService.handleJoinRequest(joinCode);
    }

    @PostMapping("/accept")
    ResponseEntity<ApiResponse<?>> joinTenantAccept(
            @Valid @RequestBody AcceptJoinRequest acceptJoinRequest,
            HttpServletRequest request){

        return joinTenantService.handleRequestAccept(acceptJoinRequest);
    }
}
