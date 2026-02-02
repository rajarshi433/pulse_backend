package com.pulse.model.entity.common;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(
        name = "gt_user_subscription_override",
        schema = "pls_global"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSubscriptionOverride {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Integer maxTenantOverride;

    private Instant effectiveEndDate;

    @Column(nullable = false)
    private Instant expiresAt;
}
