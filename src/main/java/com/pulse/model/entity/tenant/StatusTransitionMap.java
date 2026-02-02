package com.pulse.model.entity.tenant;

import com.pulse.constants.enums.AssignTypeEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Table(
        name = "t_status_transition_map"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StatusTransitionMap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "fromStatus",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_status_trans_map_from_status")
    )
    private Status statusFrom;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "toStatus",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_status_trans_map_to_status")
    )
    private Status statusTo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "authorizedRoleId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_status_trans_map_authorized_role")
    )
    private Role authorizedRole;

    @Column(nullable = false)
    private String authorizedRoleName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "eventCodeId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_status_trans_map_event_code")
    )
    private EventCode eventCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "nextRecipientRoleId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_status_trans_map_recipient_role")
    )
    private Role nextRecipientRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignTypeEnum assignType = AssignTypeEnum.INDIVIDUAL;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @Column(nullable = false)
    private String buttonName;

    private Instant effectiveEndDate;

    @Column(nullable = false)
    private String color = "WHITE";
}
