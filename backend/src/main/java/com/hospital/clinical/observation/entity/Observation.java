package com.hospital.clinical.observation.entity;

import com.hospital.clinical.observation.enums.*;
import com.hospital.encounter.entity.Encounter;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "clinical_observations",
    indexes = {
        @Index(name = "idx_observation_encounter", columnList = "encounter_id"),
        @Index(name = "idx_observation_type", columnList = "type"),
        @Index(name = "idx_observation_measured_at", columnList = "measured_at")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "encounter_id", nullable = false)
    private Encounter encounter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private ObservationType type;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal value;

    @Column(nullable = false, length = 30)
    private String unit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ObservationSource source;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "measured_at", nullable = false)
    private Instant measuredAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();

        if (measuredAt == null) {
            measuredAt = now;
        }

        createdAt = now;
    }
}