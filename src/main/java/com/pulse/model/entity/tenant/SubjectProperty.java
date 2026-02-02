package com.pulse.model.entity.tenant;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "t_subject_property"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubjectProperty {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String propertyName;

    @Column(nullable = false)
    private Long parameterId;

    private String alphaCode;
    private String textValue;
    private Long numberValue;

    @Column(columnDefinition = "TEXT")
    private String clobValue;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant effectiveEndDate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "subjectMasterId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_property_subject_master")
    )
    private SubjectMaster subjectMaster;
}
