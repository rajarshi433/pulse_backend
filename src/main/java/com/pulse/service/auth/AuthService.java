package com.pulse.service.auth;

import com.pulse.api.ApiResponse;
import com.pulse.model.dto.request.LoginRequest;
import com.pulse.model.dto.internal.AuthTokens;
import com.pulse.model.dto.request.SignUpRequest;
import com.pulse.model.dto.request.VerifyOtpRequest;
import com.pulse.model.entity.common.RefreshToken;
import com.pulse.model.entity.common.User;
import com.pulse.model.entity.common.UserSession;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseEntity;

public interface AuthService {
    User authenticate(LoginRequest loginRequest, HttpServletRequest request, HttpServletResponse response);
    void refresh(HttpServletRequest request, HttpServletResponse response);
    User signupUser(SignUpRequest signUpRequest) throws MessagingException;
    ResponseEntity<ApiResponse<?>> verifyUserOtp(VerifyOtpRequest verifyOtpRequest);
}
