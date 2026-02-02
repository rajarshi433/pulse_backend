package com.pulse.model.entity.common;


import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.List;

@Entity
@Table(
        name = "gt_user",
        uniqueConstraints = {@UniqueConstraint(columnNames = "email")},
        schema = "pls_global"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 2, max = 200)
    @Column(nullable = false)
    private String fullName;

    @NotBlank
    @Email
    @Size(max = 150)
    @Column(nullable = false)
    private String email;

    @NotBlank
    @Size(min = 4)
    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private boolean isVerified = false;

    @Column(nullable = false)
    private boolean isActive = true;

    @Column(nullable = false)
    private boolean isDisabled = false;

    @Column(nullable = false)
    private boolean orgFlag = false;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;

    @OneToMany(
            mappedBy = "user",
            orphanRemoval = true
    )
    private List<UserSession> sessions;

    @OneToMany(
            mappedBy = "user",
            orphanRemoval = true
    )
    private List<VerificationOTP> otps;


    @OneToMany(
            mappedBy = "user",
            orphanRemoval = true
    )
    private List<UserTenantMap> userTenantMaps;

    @OneToMany(
            mappedBy = "user",
            orphanRemoval = true
    )
    private List<UserSubscription> userSubscriptions;

    @OneToMany(
            mappedBy = "user",
            orphanRemoval = true
    )
    private List<TenantRegistry> tenantRegistries;
}
