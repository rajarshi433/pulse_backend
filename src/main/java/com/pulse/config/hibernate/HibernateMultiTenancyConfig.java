package com.pulse.config.hibernate;

import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class HibernateMultiTenancyConfig implements HibernatePropertiesCustomizer {

    private final MultiTenantConnectionProvider connectionProvider;
    private final CurrentTenantIdentifierResolver tenantResolver;

    public HibernateMultiTenancyConfig(
            MultiTenantConnectionProvider connectionProvider,
            CurrentTenantIdentifierResolver tenantResolver
    ) {
        this.connectionProvider = connectionProvider;
        this.tenantResolver = tenantResolver;
    }

    @Override
    public void customize(Map<String, Object> hibernateProperties) {
        hibernateProperties.put("hibernate.multiTenancy", "SCHEMA");
        hibernateProperties.put("hibernate.multi_tenant_connection_provider", connectionProvider);
        hibernateProperties.put("hibernate.multi_tenant_identifier_resolver", tenantResolver);
    }
}