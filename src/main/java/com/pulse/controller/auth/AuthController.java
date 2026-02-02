package com.pulse.controller.auth;

import com.pulse.api.ApiResponse;
import com.pulse.model.dto.request.LoginRequest;
import com.pulse.model.dto.request.SignUpRequest;
import com.pulse.model.dto.request.VerifyOtpRequest;
import com.pulse.model.dto.response.UserDataResponse;
import com.pulse.model.entity.common.User;
import com.pulse.service.auth.Impl.AuthServiceImpl;
import com.pulse.util.LoggerUtil;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthServiceImpl authService;

    public AuthController(AuthServiceImpl authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<String> signup(@Valid @RequestBody SignUpRequest signUpRequest) throws MessagingException {
        LoggerUtil.info(AuthController.class, "Inside:: signup controller");
        if (!signUpRequest.getPassword().equals(signUpRequest.getConfirmPassword())) {
            return ResponseEntity.badRequest().body("Passwords did not match");
        }

        authService.signupUser(signUpRequest);
        return ResponseEntity.ok().body("Successful");
    }

    @PostMapping("/login")
    public ResponseEntity<UserDataResponse> login(
            @Valid @RequestBody LoginRequest loginRequest,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        LoggerUtil.info(AuthController.class, "Inside:: login controller");
        User user =  authService.authenticate(loginRequest, request, response);

        LoggerUtil.info(AuthController.class, "User:: {}", UserDataResponse.from(user).toString());
        return ResponseEntity.ok(UserDataResponse.from(user));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        LoggerUtil.info(AuthController.class, "Inside:: refresh controller");
        authService.refresh(request, response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<?>> verifyUser(@Valid @RequestBody VerifyOtpRequest verifyOtpRequest) {
        return authService.verifyUserOtp(verifyOtpRequest);
    }
}
