package com.pulse.multitenacy.connection;

import com.pulse.controller.auth.AuthController;
import com.pulse.util.LoggerUtil;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

@Component
public class SchemaMultiTenantConnectionProvider implements MultiTenantConnectionProvider {

    private final DataSource dataSource;

    public SchemaMultiTenantConnectionProvider(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Connection getAnyConnection() throws SQLException {
        return dataSource.getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(Object tenantIdentifier) throws SQLException {

        LoggerUtil.info(SchemaMultiTenantConnectionProvider.class, "Inside:: SchemaMultiTenantConnectionProvider :: " +
                        "method getConnection()");

        LoggerUtil.info(SchemaMultiTenantConnectionProvider.class,
                "Switching JDBC schema to {}", tenantIdentifier);

        Connection connection = getAnyConnection();

        try (Statement stmt = connection.createStatement()) {

            // IMPORTANT: schema prefix logic
            if ("pls_global".equals(tenantIdentifier)) {
                stmt.execute("SET search_path TO pls_global");
            } else {
                stmt.execute(
                    "SET search_path TO " + tenantIdentifier + ", pls_global"
                );
            }

        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }

    @Override
    public void releaseConnection(Object tenantIdentifier, Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public boolean supportsAggressiveRelease() {
        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class unwrapType) {
        return false;
    }

    @Override
    public <T> T unwrap(Class<T> unwrapType) {
        return null;
    }
}