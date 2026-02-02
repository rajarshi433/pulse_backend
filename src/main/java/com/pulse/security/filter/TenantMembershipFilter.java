package com.pulse.security.filter;

import com.pulse.config.security.Secrets;
import com.pulse.controller.auth.AuthController;
import com.pulse.security.context.AuthenticatedUser;
import com.pulse.security.service.TenantMembershipService;
import com.pulse.util.LoggerUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class TenantMembershipFilter extends OncePerRequestFilter {

    private final TenantMembershipService tenantMembershipService;

    public TenantMembershipFilter(TenantMembershipService tenantMembershipService) {
        this.tenantMembershipService = tenantMembershipService;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith(Secrets.PATH_PREFIX + "/auth")
                || request.getRequestURI().startsWith(Secrets.PATH_PREFIX + "/provision")
                || request.getRequestURI().startsWith(Secrets.PATH_PREFIX + "/ping")
                || request.getRequestURI().startsWith(Secrets.PATH_PREFIX + "/check/get-user")
                || request.getRequestURI().startsWith(Secrets.PATH_PREFIX + "/invite/get-tenant-code");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        LoggerUtil.info(TenantMembershipFilter.class, "Inside:: TenantMembershipFilter");

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            LoggerUtil.info(TenantMembershipFilter.class, "Inside:: TenantMembershipFilter:: unauthorized");
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthenticated");
            return;
        }

        Long userId = ((AuthenticatedUser) auth.getPrincipal()).getUserId();

        boolean isMember = tenantMembershipService.isUserMemberOfTenant(userId);
        if (!isMember) {
            LoggerUtil.info(TenantMembershipFilter.class, "Inside:: TenantMembershipFilter:: USER NOT A MEMBER OF " +
                    "TENANT");

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "User does not belong to tenant"
            );
            return;
        }

        LoggerUtil.info(TenantMembershipFilter.class, "Exiting:: TenantMembershipFilter");

        filterChain.doFilter(request, response);
    }
}