package com.hospital.quality.entity;

import com.hospital.patient.entity.Patient;
import com.hospital.quality.enums.DuplicateReviewStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "duplicate_patient_reviews",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_duplicate_patient_pair",
        columnNames = {"patient_a_id", "patient_b_id"}
    ),
    indexes = {
        @Index(name = "idx_duplicate_review_status", columnList = "status"),
        @Index(name = "idx_duplicate_review_last_detected", columnList = "last_detected_at")
    }
)
public class DuplicatePatientReview {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_a_id", nullable = false)
    private Patient patientA;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_b_id", nullable = false)
    private Patient patientB;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private DuplicateReviewStatus status = DuplicateReviewStatus.OPEN;

    @Column(nullable = false)
    private int detectionCount = 1;

    @Column(name = "first_detected_at", nullable = false, updatable = false)
    private Instant firstDetectedAt;

    @Column(name = "last_detected_at", nullable = false)
    private Instant lastDetectedAt;

    @Column(name = "reviewed_by", length = 100)
    private String reviewedBy;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "decision_note", length = 1000)
    private String decisionNote;

    @Version
    private Long version;

    protected DuplicatePatientReview() {
    }

    public DuplicatePatientReview(Patient patientA, Patient patientB) {
        this.patientA = patientA;
        this.patientB = patientB;
        this.status = DuplicateReviewStatus.OPEN;
        this.detectionCount = 1;
        this.firstDetectedAt = Instant.now();
        this.lastDetectedAt = this.firstDetectedAt;
    }

    public void markDetectedAgain() {
        this.detectionCount++;
        this.lastDetectedAt = Instant.now();
    }

    public void decide(DuplicateReviewStatus status, String reviewer, String note) {
        if (this.status != DuplicateReviewStatus.OPEN
            && this.status != DuplicateReviewStatus.NEEDS_MANUAL_REVIEW) {
            throw new IllegalStateException(
                "Only open or escalated duplicate reviews can receive another decision"
            );
        }
        if (status == null || status == DuplicateReviewStatus.OPEN) {
            throw new IllegalArgumentException("A final review decision is required");
        }
        this.status = status;
        this.reviewedBy = reviewer;
        this.reviewedAt = Instant.now();
        this.decisionNote = note;
    }

    public UUID getId() { return id; }
    public Patient getPatientA() { return patientA; }
    public Patient getPatientB() { return patientB; }
    public DuplicateReviewStatus getStatus() { return status; }
    public int getDetectionCount() { return detectionCount; }
    public Instant getFirstDetectedAt() { return firstDetectedAt; }
    public Instant getLastDetectedAt() { return lastDetectedAt; }
    public String getReviewedBy() { return reviewedBy; }
    public Instant getReviewedAt() { return reviewedAt; }
    public String getDecisionNote() { return decisionNote; }
}
