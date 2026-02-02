package com.pulse.repository.tenant;

import com.pulse.model.entity.tenant.TenantUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenantUserRepository extends JpaRepository<TenantUser, Long> {
    boolean existsByUserId(Long userId);
    Optional<TenantUser> findByUserId(Long globalUserId);

    @Query("""
            SELECT tu FROM TenantUser tu
            JOIN tu.user u
            JOIN tu.userRoleMaps urm
            WHERE urm.effectiveEndDate IS NULL
            """)
    List<TenantUser> getAllTenantUserDetails();
}
