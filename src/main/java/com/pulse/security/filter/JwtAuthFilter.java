package com.pulse.security.filter;

import com.pulse.config.security.Secrets;
import com.pulse.constants.enums.JwtTokenType;
import com.pulse.model.entity.common.User;
import com.pulse.model.entity.common.UserSession;
import com.pulse.repository.common.UserSessionRepository;
import com.pulse.security.service.CustomUserDetailsService;
import com.pulse.security.context.AuthenticatedUser;
import com.pulse.security.util.CookieUtil;
import com.pulse.security.util.JwtUtil;
import com.pulse.util.payload.AccessTokenPayload;
import com.pulse.util.LoggerUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userService;
    private final CookieUtil cookieUtil;
    private final UserSessionRepository userSessionRepository;

    public JwtAuthFilter(JwtUtil jwtUtil, CustomUserDetailsService userService, CookieUtil cookieUtil, UserSessionRepository userSessionRepository) {
        this.jwtUtil = jwtUtil;
        this.userService = userService;
        this.cookieUtil = cookieUtil;
        this.userSessionRepository = userSessionRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith(Secrets.PATH_PREFIX + "/auth/")
                || path.startsWith(Secrets.PATH_PREFIX + "/ping");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        LoggerUtil.info(JwtAuthFilter.class, "Inside:: JwtAuthFilter");

        String token  = cookieUtil.extractTokenFromCookie(request, JwtTokenType.ACCESS_TOKEN);

        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            LoggerUtil.info(JwtAuthFilter.class, "Inside:: JwtAuthFilter:: token = {}", token);
            AccessTokenPayload payload = jwtUtil.verifyAccessToken(token);
            LoggerUtil.info(JwtAuthFilter.class, "Inside:: JwtAuthFilter:: AccessTokenPayload = {}", payload);


            UserSession session = userSessionRepository.findByIdWithUser(payload.getSessionId())
                    .orElseThrow(() -> new RuntimeException("Session not found"));

            LoggerUtil.info(JwtAuthFilter.class, "Inside:: JwtAuthFilter:: session = {}", session.getId());

            if (session.isRevoked()) {
                throw new RuntimeException("Session revoked");
            }

            if (session.getTokenVersion() != payload.getTokenVersion()) {
                throw new RuntimeException("Token version mismatch");
            }

            User user = session.getUser();

            LoggerUtil.info(JwtAuthFilter.class, "Inside:: JwtAuthFilter:: user = {}", user.getId());

            if (!user.isActive() || user.isDisabled()) {
                throw new RuntimeException("User disabled");
            }

            LoggerUtil.info(JwtAuthFilter.class, "Inside:: JwtAuthFilter:: before principal");
            AuthenticatedUser principal = new AuthenticatedUser(user.getId(), user.getEmail());
            LoggerUtil.info(JwtAuthFilter.class, "Inside:: JwtAuthFilter:: after principal");

            LoggerUtil.info(JwtAuthFilter.class, "Inside:: JwtAuthFilter :: principal = {}", principal);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            principal,
                            null,
                            null
                    );

            LoggerUtil.info(JwtAuthFilter.class, "Inside:: JwtAuthFilter:: authentication = {}", authentication);

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );


            SecurityContextHolder
                    .getContext()
                    .setAuthentication(authentication);

            LoggerUtil.info(JwtAuthFilter.class, "Inside:: JwtAuthFilter:: after securityContextHoler");

        } catch (Exception ex) {
            LoggerUtil.info(JwtAuthFilter.class, "Inside:: JwtAuthFilter:: exception :: {}", ex);
            SecurityContextHolder.clearContext();
//            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//            return;
        }

        filterChain.doFilter(request, response);
    }
}