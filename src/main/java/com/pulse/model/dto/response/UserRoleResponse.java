package com.pulse.model.dto.response;

import lombok.Data;

import java.time.Instant;
import java.util.List;

@Data
public class UserRoleResponse {

    private Long id;
    private Long tenantUserId;
    private List<RoleResponse> roles;
    private Instant createdAt;
}

