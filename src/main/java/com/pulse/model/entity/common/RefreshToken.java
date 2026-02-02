package com.pulse.model.entity.common;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "gt_refresh_token",
        uniqueConstraints = {@UniqueConstraint(columnNames = "rtId")},
        schema = "pls_global"
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "sessionId",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_refresh_token_user_session")
    )
    private UserSession session;

    @Column(nullable = false)
    private UUID rtId;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant consumedAt;
    private Long replacedBy;
    private String createdByIp;
    private String createdByUa;
}
