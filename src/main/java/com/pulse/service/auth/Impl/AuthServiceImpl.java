package com.pulse.service.auth.Impl;

import com.pulse.api.ApiResponse;
import com.pulse.config.security.PasswordConfig;
import com.pulse.config.security.Secrets;
import com.pulse.constants.enums.JwtTokenType;
import com.pulse.model.dto.request.LoginRequest;
import com.pulse.model.dto.request.SignUpRequest;
import com.pulse.model.dto.request.VerifyOtpRequest;
import com.pulse.model.entity.common.RefreshToken;
import com.pulse.model.entity.common.User;
import com.pulse.model.entity.common.UserSession;
import com.pulse.repository.common.GlobalUserRepository;
import com.pulse.repository.common.RefreshTokenRepository;
import com.pulse.repository.common.UserSessionRepository;
import com.pulse.security.context.AuthenticatedUser;
import com.pulse.security.util.CookieUtil;
import com.pulse.security.util.JwtUtil;
import com.pulse.security.util.RequestMetadataUtil;
import com.pulse.service.auth.AuthService;
import com.pulse.service.common.OtpService;
import com.pulse.util.payload.AccessTokenPayload;
import com.pulse.util.LoggerUtil;
import com.pulse.util.payload.RefreshTokenPayload;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class AuthServiceImpl implements AuthService {

    private final GlobalUserRepository globalUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserSessionRepository userSessionRepository;
    private final JwtUtil jwtUtil;
    private final CookieUtil cookieUtil;
    private final RequestMetadataUtil requestMetadataUtil;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordConfig passwordConfig;
    private final OtpService otpService;

    public AuthServiceImpl(GlobalUserRepository globalUserRepository, PasswordEncoder passwordEncoder, UserSessionRepository userSessionRepository, JwtUtil jwtUtil, CookieUtil cookieUtil, RequestMetadataUtil requestMetadataUtil, RefreshTokenRepository refreshTokenRepository, PasswordConfig passwordConfig, OtpService otpService) {
        this.globalUserRepository = globalUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.userSessionRepository = userSessionRepository;
        this.jwtUtil = jwtUtil;
        this.cookieUtil = cookieUtil;
        this.requestMetadataUtil = requestMetadataUtil;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordConfig = passwordConfig;
        this.otpService = otpService;
    }

    @Override
    @Transactional
    public User authenticate(LoginRequest loginRequest,
                                   HttpServletRequest request,
                                   HttpServletResponse response) {

        LoggerUtil.info(AuthServiceImpl.class, "Inside:: AuthServiceImpl:: authenticate");

        User user = globalUserRepository.findByEmail(loginRequest.getEmail().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!user.isVerified()) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }

        if (!user.isActive() || user.isDisabled()) {
            throw new RuntimeException("User disabled");
        }

        // Create Session
        UserSession savedSession = userSessionRepository.save(createUserSession(user));

        // Create Refresh Token
        RefreshToken savedRefreshToken = refreshTokenRepository.save(createRefreshToken(savedSession, request));

        String accessToken = jwtUtil.generateAccessToken(
            new AccessTokenPayload(
                    user.getId(),
                    savedSession.getId(),
                    savedSession.getTokenVersion()
            )
        );

        String refreshToken = jwtUtil.generateRefreshToken(
                new RefreshTokenPayload(
                        savedRefreshToken.getRtId(),
                        savedSession.getId()
                )
        );

        // Set Authenticated User Context
        AuthenticatedUser principal = new AuthenticatedUser(user.getId(), user.getEmail());

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("AUTHENTICATED"))
        );

        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        response.addCookie(cookieUtil.createAccessCookie(accessToken));
        response.addCookie(cookieUtil.createRefreshCookie(refreshToken));

        return user;
    }

    public UserSession createUserSession(User user) {

        LoggerUtil.info(AuthServiceImpl.class, "Inside:: AuthServiceImpl:: createUserSession");

        UserSession userSession = new UserSession();

        userSession.setUser(user);
        userSession.setTokenVersion(1);
        userSession.setRevoked(false);

        return userSession;
    }

    public RefreshToken createRefreshToken(UserSession userSession, HttpServletRequest request) {

        LoggerUtil.info(AuthServiceImpl.class, "Inside:: AuthServiceImpl:: createRefreshToken");

        RefreshToken refreshToken = new RefreshToken();

        UUID rtId = UUID.randomUUID();

        refreshToken.setSession(userSession);
        refreshToken.setRtId(rtId);
        refreshToken.setExpiresAt(Instant.now().plus(Secrets.REFRESH_TOKEN_TTL_SECONDS, ChronoUnit.SECONDS));
        refreshToken.setCreatedByIp(requestMetadataUtil.getClientIp(request));
        refreshToken.setCreatedByUa(requestMetadataUtil.getUserAgent(request));

        return refreshToken;
    }

    @Override
    @Transactional
    public void refresh(HttpServletRequest request, HttpServletResponse response) {

        LoggerUtil.info(AuthServiceImpl.class, "Inside:: AuthServiceImpl:: refresh");

        String token = cookieUtil.extractTokenFromCookie(request, JwtTokenType.REFRESH_TOKEN);

        if (token == null) {
            throw new RuntimeException("Unauthorized");
        }

        RefreshTokenPayload payload = jwtUtil.verifyRefreshToken(token);
        UUID rtId = payload.getRtId();
        Long sessionId = payload.getSessionId();

        RefreshToken tokenRow = refreshTokenRepository.findByRtId(rtId)
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

        if (tokenRow.getSession() == null) {
            throw new RuntimeException("Invalid refresh token");
        }

        if (tokenRow.getSession().getId() != sessionId) {
            revokeUserSession(sessionId, tokenRow.getId());
            throw new RuntimeException("Invalid refresh token");
        }

        // Replay detection
        if (tokenRow.getConsumedAt() != null) {
            revokeUserSession(sessionId, tokenRow.getId());
            throw new RuntimeException("Invalid refresh token");
        }

        // Expiry
        if (tokenRow.getExpiresAt().isBefore(Instant.now())) {
            revokeUserSession(sessionId, tokenRow.getId());
            throw new RuntimeException("Invalid refresh token");
        }

        UserSession session = tokenRow.getSession();

        UUID newRtId = UUID.randomUUID();
        Instant newExpiry = Instant.now().plus(Secrets.REFRESH_TOKEN_TTL_SECONDS, ChronoUnit.SECONDS);

        RefreshToken newRefreshToken = new RefreshToken();
        newRefreshToken.setSession(session);
        newRefreshToken.setRtId(newRtId);
        newRefreshToken.setExpiresAt(newExpiry);
        newRefreshToken.setCreatedByIp(requestMetadataUtil.getClientIp(request));
        newRefreshToken.setCreatedByUa(requestMetadataUtil.getUserAgent(request));

        // Create a new refresh token
        RefreshToken savedRefreshToken = refreshTokenRepository.save(newRefreshToken);

        // Consume the previous one
        RefreshToken refreshTokenRow = refreshTokenRepository.findByRtIdForUpdate(tokenRow.getId())
                .orElseThrow(() -> new RuntimeException("Invalid refresh token"));
        refreshTokenRow.setConsumedAt(Instant.now());
        refreshTokenRow.setReplacedBy(savedRefreshToken.getId());

        // Invalidate all old access tokens
        session.setTokenVersion(session.getTokenVersion() + 1);
        userSessionRepository.save(session);

        // Issue new tokens
        String accessToken = jwtUtil.generateAccessToken(
                new AccessTokenPayload(
                        session.getUser().getId(),
                        session.getId(),
                        session.getTokenVersion()
                )
        );

        String refreshToken = jwtUtil.generateRefreshToken(
                new RefreshTokenPayload(
                        newRtId,
                        session.getId()
                )
        );

        response.addCookie(cookieUtil.createAccessCookie(accessToken));
        response.addCookie(cookieUtil.createRefreshCookie(refreshToken));
    }

    @Override
    @Transactional
    public User signupUser(SignUpRequest signUpRequest) throws MessagingException {

        LoggerUtil.info(AuthServiceImpl.class, "Inside:: AuthServiceImpl:: signupUser");

        User exitstingUser = globalUserRepository.findByEmail(signUpRequest.getEmail().toLowerCase())
                .orElse(null);

        if (exitstingUser == null) {

            User user = new User();
            user.setFullName(signUpRequest.getFullName());
            user.setEmail(signUpRequest.getEmail().toLowerCase());
            user.setPassword(passwordConfig.passwordEncoder().encode(signUpRequest.getPassword()));
            user.setVerified(false);
            user.setActive(true);
            user.setDisabled(false);

            User savedUser = globalUserRepository.save(user);

            otpService.sendSignupOtp(signUpRequest.getEmail().toLowerCase(), savedUser);

            return savedUser;

        } else if (exitstingUser.isVerified()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User already exists");
        }

        otpService.sendSignupOtp(signUpRequest.getEmail().toLowerCase(), exitstingUser);
        return exitstingUser;

    }

    @Transactional
    public void revokeUserSession(Long sessionId, Long prevTokenId) {
        LoggerUtil.info(AuthServiceImpl.class, "Inside:: AuthServiceImpl:: revokeUserSession");
        userSessionRepository.revokeSession(sessionId);
        refreshTokenRepository.consumeAllTokensBySession(Instant.now(), prevTokenId, sessionId);
    }

    @Transactional
    @Override
    public ResponseEntity<ApiResponse<?>> verifyUserOtp(VerifyOtpRequest verifyOtpRequest) {

        otpService.verifySignupOtp(verifyOtpRequest.getEmail(), verifyOtpRequest.getOtp());
        User user = globalUserRepository.findByEmail(verifyOtpRequest.getEmail())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No user found with this email"));

        user.setVerified(true);

        return new ResponseEntity<>(
                new ApiResponse<>(
                        "Success",
                        null
                ),
                HttpStatus.OK
        );
    }
}
