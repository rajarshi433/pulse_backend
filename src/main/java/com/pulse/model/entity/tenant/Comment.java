package com.pulse.model.entity.tenant;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.List;

@Entity
@Table(
        name = "t_subject_comment"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "subjectMasterId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_comment_subject_master")
    )
    private SubjectMaster subjectMaster;

    @Column(nullable = false, updatable = false, columnDefinition = "TEXT")
    private String commentBody;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "createdBy",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_comment_tenant_user")
    )
    private TenantUser tenantUser;

    @OneToMany(
            mappedBy = "comment",
            orphanRemoval = true
    )
    private List<Document> documents;

    @OneToOne(
            mappedBy = "comment"
    )
    private SubjectTracking subjectTracking;
}
