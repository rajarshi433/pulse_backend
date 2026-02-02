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
        name = "t_subject_master",
        uniqueConstraints = {@UniqueConstraint(
                name = "uk_subject_name_workspace_id",
                columnNames = {"subjectName", "workspaceId"}
        )}
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubjectMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String subjectName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "createdBy",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_master_user_created_by")
    )
    private TenantUser userCreatedBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "updatedBy",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_master_user_updated_by")
    )
    private TenantUser userUpdatedBy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "currentOwner",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_master_user_current_owner")
    )
    private TenantUser userCurrentOwner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "currentStatusId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_master_current_status")
    )
    private Status currentStatus;

    private Long parentSubjectId;
    private Long childSubjectId;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @OneToMany(
        mappedBy = "subjectMaster",
        orphanRemoval = true
    )
    private List<Comment> comments;

    @OneToMany(
            mappedBy = "subjectMaster",
            orphanRemoval = true
    )
    private List<Document> documents;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "workspaceId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_master_workspace")
    )
    private Workspace workspace;

    @OneToMany(
            mappedBy = "subjectMaster",
            orphanRemoval = true
    )
    private List<SubjectProperty> subjectProperties;

    @OneToMany(
            mappedBy = "subjectMaster",
            orphanRemoval = true
    )
    private List<SubjectTracking> subjectTrackings;

    @Version
    private Long version;
}
