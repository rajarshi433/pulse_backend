package com.pulse.model.entity.common;

import com.pulse.constants.enums.Country;
import com.pulse.constants.enums.CurrencyEnum;
import com.pulse.constants.enums.SubscriptionTier;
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
        name = "gt_subscription_plan",
        uniqueConstraints = {@UniqueConstraint(
                name = "uk_plan_code",
                columnNames = {"code"}
        )},
        schema = "pls_global"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubscriptionTier code;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Integer maxTenants;

    @Column(nullable = false)
    private boolean canCreateTenant = false;

    @Column(nullable = false)
    private Integer monthlyPrice;

    @Column(nullable = false)
    private Integer yearlyPrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CurrencyEnum currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Country country;

    @Column(nullable = false)
    private boolean isCustom = false;

    @Column(nullable = false)
    private boolean isActive = true;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @OneToMany(
            mappedBy = "subscriptionPlan",
            orphanRemoval = true
    )
    private List<UserSubscription> userSubscriptions;
}
