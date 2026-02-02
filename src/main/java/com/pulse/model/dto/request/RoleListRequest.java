package com.pulse.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class RoleListRequest {

    @NotNull
    @Positive
    private Long roleId;

    @NotBlank
    private String roleName;
}
