package com.pulse.model.entity.common;

import com.pulse.constants.enums.TenantProvisioningStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "gt_tenant_registry",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"tenantCode"})},
        schema = "pls_global"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TenantRegistry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String tenantCode;

    @Column(nullable = false, length = 100)
    private String tenantSchema;

    @Column(nullable = false, length = 100)
    private String joinCode;

    @CreationTimestamp
    @Column(nullable = false)
    private Instant createdAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TenantProvisioningStatus status;

    private Instant activatedAt;

    @Column(length = 2000, columnDefinition = "TEXT")
    private String errorMessage;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "createdBy",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_tenant_registry_user")
    )
    private User user;
}
