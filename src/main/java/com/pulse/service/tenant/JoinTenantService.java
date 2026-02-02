package com.pulse.service.tenant;

import com.pulse.api.ApiResponse;
import com.pulse.model.dto.request.AcceptJoinRequest;
import org.springframework.http.ResponseEntity;

public interface JoinTenantService {
    ResponseEntity<ApiResponse<?>> handleJoinRequest(String joinCode);
    ResponseEntity<ApiResponse<?>> handleRequestAccept(AcceptJoinRequest acceptJoinRequest);
}
