package com.pulse.model.dto.response;

import lombok.Data;

import java.time.Instant;

@Data
public class RoleResponse {

    private long id;
    private String roleName;
    private String displayName;
    private Instant createdAt;
    private Instant updatedAt;
}
