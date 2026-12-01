package com.hospital.clinical.diagnosis.entity;

import com.hospital.clinical.diagnosis.enums.DiagnosisStatus;
import com.hospital.clinical.diagnosis.enums.DiagnosisType;
import com.hospital.encounter.entity.Encounter;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "diagnoses",
    indexes = {
        @Index(name = "idx_diagnosis_encounter", columnList = "encounter_id"),
        @Index(name = "idx_diagnosis_code", columnList = "code")
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Diagnosis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "encounter_id", nullable = false)
    private Encounter encounter;

    @Column(nullable = false, length = 30)
    private String codeSystem;

    @Column(nullable = false, length = 30)
    private String code;

    @Column(nullable = false, length = 255)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DiagnosisType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private DiagnosisStatus status = DiagnosisStatus.ACTIVE;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(nullable = false)
    private Instant recordedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (recordedAt == null) recordedAt = now;
        createdAt = now;
    }
}