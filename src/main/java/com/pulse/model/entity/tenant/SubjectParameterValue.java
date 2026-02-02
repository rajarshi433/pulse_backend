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
        name = "t_subject_parameter_value"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubjectParameterValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "subjectParameterId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_parameter_value_subject_parameter")
    )
    private SubjectParameter subjectParameter;

    @Column(nullable = false)
    private String parameterValue;

    @Column(nullable = false)
    private Long parameterValuePriority;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant effectiveEndDate;
}
