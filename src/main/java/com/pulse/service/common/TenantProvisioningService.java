package com.pulse.service.common;

import com.pulse.constants.enums.TenantProvisioningStatus;
import com.pulse.repository.tenant.TenantProvisioningRepository;
import com.pulse.security.context.AuthenticatedUser;
import com.pulse.util.LoggerUtil;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

@Service
@Transactional
public class TenantProvisioningService {

    private final DataSource dataSource;
    private final TenantProvisioningRepository tenantProvisioningRepository;
    private final JdbcTemplate jdbcTemplate;

    public TenantProvisioningService(DataSource dataSource, TenantProvisioningRepository tenantProvisioningRepository, JdbcTemplate jdbcTemplate) {
        this.dataSource = dataSource;
        this.tenantProvisioningRepository = tenantProvisioningRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void provisionTenant(String tenantCode, String tenantName) {

        LoggerUtil.info(TenantProvisioningService.class, "Entering into provisionTenant with tenantCode: {}", tenantCode);

        if (tenantProvisioningRepository
                .existsByTenantCodeAndStatusIn(
                        tenantCode, List.of("PROVISIONING", "ACTIVE"))) {

            throw new IllegalStateException(
                    "Tenant already exists or is being provisioned: " + tenantCode
            );
        }

        LoggerUtil.info(TenantProvisioningService.class, "Before calling procedure");

        try {
            jdbcTemplate.execute((Connection con) -> {
                try (PreparedStatement ps = con.prepareStatement("CALL pls_global.create_tenant(?,?,?)")) {
                    ps.setString(1, tenantCode);
                    ps.setLong(2, AuthenticatedUser.getCurrentUserId());
                    ps.setString(3, tenantName);
                    ps.execute();
                }
                return null;
            });

            LoggerUtil.info(TenantProvisioningService.class, "Before calling procedure in provisionTenant");

        } catch (DataIntegrityViolationException ex) {
            LoggerUtil.info(TenantProvisioningService.class, "Inside exception in provisionTenant: {}", ex);
            LoggerUtil.info(TenantProvisioningService.class, "Before calling tenantProvisioningRepository to update " +
                    "status as FAILED");

            tenantProvisioningRepository.updateTenantRegistryStatus(
                    TenantProvisioningStatus.PROVISIONING.toString(),
                    ex.getMessage(),
                    tenantCode,
                    TenantProvisioningStatus.FAILED.toString()
            );

            LoggerUtil.info(TenantProvisioningService.class, "After updating TenantRegistryStatus to FAILED");
            throw new RuntimeException("An error occurred provisioning tenant", ex);
        } catch (DataAccessException ex) {
            LoggerUtil.info(TenantProvisioningService.class, "Inside exception in provisionTenant: {}", ex);
            LoggerUtil.info(TenantProvisioningService.class, "Before calling tenantProvisioningRepository to update " +
                    "status as FAILED");

            tenantProvisioningRepository.updateTenantRegistryStatus(
                    TenantProvisioningStatus.PROVISIONING.toString(),
                    ex.getMessage(),
                    tenantCode,
                    TenantProvisioningStatus.FAILED.toString()
            );

            LoggerUtil.info(TenantProvisioningService.class, "After updating TenantRegistryStatus to FAILED");
            throw new RuntimeException("Tenant provisioning failed", ex);
        } catch (Exception ex) {
            LoggerUtil.info(TenantProvisioningService.class, "Inside exception in provisionTenant: {}", ex);
            LoggerUtil.info(TenantProvisioningService.class, "Before calling tenantProvisioningRepository to update " +
                    "status as FAILED");

            tenantProvisioningRepository.updateTenantRegistryStatus(
                    TenantProvisioningStatus.PROVISIONING.toString(),
                    ex.getMessage(),
                    tenantCode,
                    TenantProvisioningStatus.FAILED.toString()
            );

            LoggerUtil.info(TenantProvisioningService.class, "After updating TenantRegistryStatus to FAILED");
            throw new RuntimeException("Something went wrong while provisioning tenant", ex);
        }

        LoggerUtil.info(TenantProvisioningService.class, "After calling procedure in provisionTenant");
    }
}