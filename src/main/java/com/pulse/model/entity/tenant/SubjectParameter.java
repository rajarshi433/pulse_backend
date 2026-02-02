package com.pulse.model.entity.tenant;

import com.pulse.constants.enums.DataTypeEnum;
import com.pulse.constants.enums.FieldTypeEnum;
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
        name = "t_subject_parameter"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubjectParameter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String propertyName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DataTypeEnum dataType = DataTypeEnum.TEXT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FieldTypeEnum fieldType = FieldTypeEnum.TEXTBOX;

    @Column(nullable = false)
    private Integer dataLength = 255;

    @Column(nullable = false)
    private Integer groupNo = 1;

    @Column(nullable = false)
    private Integer groupPriority = 1;

    @Column(nullable = false)
    private Integer groupPropertyPriority = 1;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "workspaceId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_parameter_workspace")
    )
    private Workspace workspace;

    @Column(nullable = false)
    private String workspaceName;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant effectiveEndDate;

    @Column(nullable = false)
    private boolean isEditable = true;

    @Column(nullable = false)
    private boolean isRequired = true;

    @OneToMany(
            mappedBy = "subjectParameter"
    )
    private List<SubjectParameterValue> subjectParameterValues;
}
