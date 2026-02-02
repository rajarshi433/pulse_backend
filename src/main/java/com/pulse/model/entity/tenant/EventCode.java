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
        name = "t_event_code",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"code"})}
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventCode {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String code;

    @Column(columnDefinition = "TEXT")
    private String description;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    @OneToMany(
            mappedBy = "eventCode",
            orphanRemoval = true
    )
    private List<StatusTransitionMap> statusTransitionMaps;
}
