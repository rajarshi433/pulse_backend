package com.pulse.model.entity.tenant;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "t_user_role_map",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_role_id_tenant_user_id",
                        columnNames = {"roleId", "tenantUserId"}
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleMap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "tenantUserId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_user_role_map_tenant_user")
    )
    private TenantUser tenantUser;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "roleId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_user_role_map_role")
    )
    private Role role;
    
    @Column(nullable = false)
    private String roleName;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant effectiveEndDate;
}
