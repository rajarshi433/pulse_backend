package com.pulse.model.entity.tenant;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "t_subject_document"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "subjectMasterId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_document_subject_master")
    )
    private SubjectMaster subjectMaster;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "createdBy",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_document_tenant_user")
    )
    private TenantUser tenantUser;

    @Column(nullable = false, updatable = false)
    private String path;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "commentId",
            foreignKey = @ForeignKey(name = "fk_document_comment")
    )
    private Comment comment;
}
