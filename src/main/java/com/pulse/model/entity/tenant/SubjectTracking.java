package com.pulse.model.entity.tenant;

import com.pulse.constants.enums.AssignTypeEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "t_subject_tracking"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubjectTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long eventCode;

    @Column(nullable = false)
    private Long createdBy;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Long assignedTo;

    @Enumerated(EnumType.STRING)
    private AssignTypeEnum assignType;

    private String operation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "subjectMasterId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_subject_tracking_subject_master")
    )
    private SubjectMaster subjectMaster;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "commentId",
            foreignKey = @ForeignKey(name = "fk_subject_tracking_comment")
    )
    private Comment comment;
}
