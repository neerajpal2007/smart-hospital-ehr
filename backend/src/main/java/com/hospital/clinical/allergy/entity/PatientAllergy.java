package com.hospital.clinical.allergy.entity;

import com.hospital.clinical.allergy.enums.*;
import com.hospital.encounter.entity.Encounter;
import com.hospital.patient.entity.Patient;
import com.hospital.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "patient_allergies", indexes = {
    @Index(name = "idx_allergy_patient", columnList = "patient_id"),
    @Index(name = "idx_allergy_status", columnList = "status"),
    @Index(name = "idx_allergy_category", columnList = "category")
})
public class PatientAllergy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_during_encounter_id")
    private Encounter recordedDuringEncounter;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recorded_by_user_id", nullable = false)
    private User recordedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by_user_id")
    private User verifiedBy;

    @Column(nullable = false, length = 160)
    private String allergen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AllergyCategory category;

    @Column(length = 1000)
    private String reaction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AllergySeverity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AllergyStatus status = AllergyStatus.REPORTED;

    private LocalDate onsetDate;

    @Column(length = 3000)
    private String notes;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    private Instant verifiedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient value) { patient = value; }
    public Encounter getRecordedDuringEncounter() { return recordedDuringEncounter; }
    public void setRecordedDuringEncounter(Encounter value) { recordedDuringEncounter = value; }
    public User getRecordedBy() { return recordedBy; }
    public void setRecordedBy(User value) { recordedBy = value; }
    public User getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(User value) { verifiedBy = value; }
    public String getAllergen() { return allergen; }
    public void setAllergen(String value) { allergen = value; }
    public AllergyCategory getCategory() { return category; }
    public void setCategory(AllergyCategory value) { category = value; }
    public String getReaction() { return reaction; }
    public void setReaction(String value) { reaction = value; }
    public AllergySeverity getSeverity() { return severity; }
    public void setSeverity(AllergySeverity value) { severity = value; }
    public AllergyStatus getStatus() { return status; }
    public void setStatus(AllergyStatus value) { status = value; }
    public LocalDate getOnsetDate() { return onsetDate; }
    public void setOnsetDate(LocalDate value) { onsetDate = value; }
    public String getNotes() { return notes; }
    public void setNotes(String value) { notes = value; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getVerifiedAt() { return verifiedAt; }
    public void setVerifiedAt(Instant value) { verifiedAt = value; }
}
