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
        name = "t_status",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"statusName", "displayName"})}
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Status {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String statusName;

    @Column(nullable = false)
    private String displayName;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @Column(nullable = false)
    private boolean isInitial = false;

    @Column(nullable = false)
    private boolean isFinal = false;

    private Instant effectiveEndDate;

    @OneToOne(
            mappedBy = "statusFrom",
            orphanRemoval = true
    )
    private List<StatusTransitionMap> statusTransitionMapsFrom;

    @OneToOne(
            mappedBy = "statusTo",
            orphanRemoval = true
    )
    private List<StatusTransitionMap> statusTransitionMapsTo;

    @OneToOne(
            mappedBy = "currentStatus"
    )
    private List<SubjectMaster> subjectMasters;
}