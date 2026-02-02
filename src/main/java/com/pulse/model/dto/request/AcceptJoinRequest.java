package com.pulse.model.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.util.List;

@Data
public class AcceptJoinRequest {

    @NotNull
    @Positive
    private Long joinRequestId;

    @NotNull
    @Positive
    private Long userId; // Id from gt_user

    @NotEmpty
    private List<RoleListRequest> roles;
}
