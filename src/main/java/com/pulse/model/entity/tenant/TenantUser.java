package com.pulse.model.entity.tenant;

import com.pulse.model.entity.common.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(
        name = "t_tenant_user",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_tenant_user_id",
                        columnNames = {"userId"}
                )
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TenantUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            referencedColumnName = "id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_tenant_user_user")
    )
    private User user;

    @Column(nullable = false)
    private boolean isActive = true;

    @OneToMany(
            mappedBy = "tenantUser"
    )
    private List<Comment> comments;

    @OneToMany(
            mappedBy = "tenantUser"
    )
    private List<Document> documents;

    @OneToMany(
            mappedBy = "userCreatedBy"
    )
    private List<SubjectMaster> subjectMastersCreatedBy;

    @OneToMany(
            mappedBy = "userUpdatedBy"
    )
    private List<SubjectMaster> subjectMastersUpdatedBy;

    @OneToMany(
            mappedBy = "userCurrentOwner"
    )
    private List<SubjectMaster> subjectMastersCurrentOwner;

    @OneToMany(
            mappedBy = "tenantUser",
            orphanRemoval = true
    )
    private List<UserRoleMap> userRoleMaps;
}
