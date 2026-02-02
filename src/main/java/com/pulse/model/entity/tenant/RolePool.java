package com.pulse.model.entity.tenant;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "t_role_pool"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolePool {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String poolName;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "roleId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_role_pool_role")
    )
    private Role role;

    @Column(nullable = false)
    private String roleName;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
