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
        name = "t_workspace",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"workspaceName"})}
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Workspace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String workspaceName;

    private String description;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @Column(nullable = false)
    private boolean isActive = true;

    @Column(nullable = false)
    private Long lastSequence = 0L;

    @Column(nullable = false)
    private String prefix;

    private String suffix;

    @OneToMany(
            mappedBy = "workspace"
    )
    private List<SubjectParameter> subjectParameters;

    @OneToMany(
            mappedBy = "workspace"
    )
    private List<SubjectMaster> subjectMasters;

    @Version
    private Long version;
}
