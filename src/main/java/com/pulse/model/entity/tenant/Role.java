package com.pulse.model.entity.tenant;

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
        name = "t_role",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"roleName", "displayName"})}
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String roleName;

    @Column(nullable = false)
    private String displayName;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    private Instant effectiveEndDate;

    @OneToOne(
            mappedBy = "role",
            orphanRemoval = true
    )
    private RolePool rolePool;

    @OneToMany(
            mappedBy = "authorizedRole",
            orphanRemoval = true
    )
    private List<StatusTransitionMap> statusTransitionMapsAuthorizedRole;

    @OneToMany(
            mappedBy = "nextRecipientRole",
            orphanRemoval = true
    )
    private List<StatusTransitionMap> statusTransitionMapsNextRecipientRole;

    @OneToMany(
            mappedBy = "role",
            orphanRemoval = true
    )
    private List<UserRoleMap> userRoleMaps;
}
