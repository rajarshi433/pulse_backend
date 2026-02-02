package com.pulse.controller.test;

import com.pulse.security.context.AuthenticatedUser;
import com.pulse.security.context.TenantContext;
import com.pulse.api.ApiResponse;
import com.pulse.util.LoggerUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/check")
public class Check {

    @GetMapping("/get-user")
    public ResponseEntity<ApiResponse<AuthenticatedUser>> getLoggedInUser() {
        LoggerUtil.info(Check.class, "Inside get-user controller");
        AuthenticatedUser user = AuthenticatedUser.getCurrentUser();
        return new ResponseEntity<>(
                new ApiResponse<>(
                        "Success",
                        user
                ),
                HttpStatus.OK
        );
    }

    @GetMapping("/get-current-schema")
    public ResponseEntity<ApiResponse<String>> getCurrentSchema() {
        LoggerUtil.info(Check.class, "Inside get-current-schema controller");
        AuthenticatedUser user = AuthenticatedUser.getCurrentUser();
        LoggerUtil.info(Check.class, "Inside get-current-schema controller:: Logged in user = {}", user.toString());

        return new ResponseEntity<>(
                new ApiResponse<>(
                        "Success",
                        "Current Schema = " + TenantContext.getSchema()
                ),
                HttpStatus.OK
        );
    }
}
