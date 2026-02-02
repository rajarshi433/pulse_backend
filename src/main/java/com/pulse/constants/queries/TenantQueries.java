package com.pulse.constants.queries;

public final class TenantQueries {

    private TenantQueries() {}

    public static final String UPDATE_TENANT_REGISTRY_STATUS = "UPDATE pls_global.gt_tenant_registry " +
            "SET status = :currStatus, " +
            "error_message = :errorMessage " +
            "WHERE tenant_code = :tenantCode " +
            "AND status = :prevStatus";

    public static final String GET_ROLES_BY_TENANT_USER_ID = """
            SELECT role_id FROM t_user_role_map
            WHERE tenant_user_id = :tenantUserId
            AND effective_end_date IS NULL;
            """;

    public static final String GET_ROLES_BY_GLOBAL_USER_ID = """
            SELECT urm.*
            FROM pls_global.gt_user u, t_tenant_user tu, t_user_role_map urm
            WHERE u.id = tu.user_id
            AND tu.id = urm.tenant_user_id
            AND urm.effective_end_date IS NULL
            AND tu.is_active = TRUE
            AND u.is_active = TRUE
            AND u.id = :globalUserId;
            """;
}
