package com.pulse.model.entity.tenant;

import com.pulse.constants.enums.TenantStatus;
import com.pulse.model.entity.common.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.List;

@Entity
@Table(
        name = "t_tenant_master",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"tenantCode", "joinCode"})}
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TenantMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String tenantName;

    @Column(nullable = false)
    private String tenantCode;

    @Column(nullable = false)
    private String tenantSchema;

    @Column(nullable = false)
    private String joinCode;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "createdBy",
            referencedColumnName = "id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_tenant_master_user")
    )
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TenantStatus status;

    @Column(nullable = false)
    private boolean isActive = true;

    @Column(nullable = false)
    private boolean isDisabled = false;
}
