package com.pulse.multitenacy.resolver;

import com.pulse.controller.auth.AuthController;
import com.pulse.security.context.TenantContext;
import com.pulse.util.LoggerUtil;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.stereotype.Component;

@Component
public class CurrentTenantIdentifierResolverImpl implements CurrentTenantIdentifierResolver {

    private static final String DEFAULT_SCHEMA = "pls_global";

    @Override
    public String resolveCurrentTenantIdentifier() {
        LoggerUtil.info(CurrentTenantIdentifierResolverImpl.class, "Inside:: CurrentTenantIdentifierResolverImpl:: " +
                "method resolveCurrentTenantIdentifier()");
        String schema = TenantContext.getSchema();
        String resolvedSchema = (schema != null) ? schema : DEFAULT_SCHEMA;

        LoggerUtil.info(CurrentTenantIdentifierResolverImpl.class, "Inside:: CurrentTenantIdentifierResolverImpl:: " +
                "schema :: {}", resolvedSchema);
        return resolvedSchema;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}