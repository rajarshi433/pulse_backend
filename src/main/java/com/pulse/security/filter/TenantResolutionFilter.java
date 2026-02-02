package com.pulse.security.filter;

import com.github.benmanes.caffeine.cache.Cache;
import com.pulse.config.security.Secrets;
import com.pulse.constants.enums.TenantProvisioningStatus;
import com.pulse.model.entity.common.TenantRegistry;
import com.pulse.repository.common.TenantRegistryRepository;
import com.pulse.security.context.TenantContext;
import com.pulse.util.LoggerUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.sql.DataSource;
import java.io.IOException;

@Component
public class TenantResolutionFilter extends OncePerRequestFilter {

    private static final String TENANT_HEADER = "X-Tenant-Id";
    private final DataSource dataSource;
    private final TenantRegistryRepository tenantRegistryRepository;
    private final Cache<String, String> tenantSchemaCache;

    public TenantResolutionFilter(DataSource dataSource, TenantRegistryRepository tenantRegistryRepository, Cache tenantSchemaCache) {
        this.dataSource = dataSource;
        this.tenantRegistryRepository = tenantRegistryRepository;
        this.tenantSchemaCache = tenantSchemaCache;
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

        LoggerUtil.info(TenantResolutionFilter.class, "Inside:: TenantResolutionFilter");

        String tenantCode = request.getHeader(TENANT_HEADER);

        if (tenantCode == null || tenantCode.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Missing X-Tenant-Id header"
            );
            return;
        }

        String schema = tenantSchemaCache.get(tenantCode, code ->
                tenantRegistryRepository.findByTenantCodeAndStatus(code, TenantProvisioningStatus.ACTIVE)
                        .map(TenantRegistry::getTenantSchema)
                        .orElseThrow(
                                () ->
                                        new IllegalStateException("Invalid tenant: " + code)
                        ));

        LoggerUtil.info(TenantResolutionFilter.class, "Inside:: TenantResolutionFilter:: schema = {}", schema);


        try {
            TenantContext.setSchema(schema);
            LoggerUtil.info(TenantResolutionFilter.class, "Exiting:: TenantResolutionFilter");
            filterChain.doFilter(request, response);
        } finally {
            LoggerUtil.info(TenantResolutionFilter.class, "Inside:: TenantResolutionFilter:: finally block");
            TenantContext.clear();
        }
    }
}