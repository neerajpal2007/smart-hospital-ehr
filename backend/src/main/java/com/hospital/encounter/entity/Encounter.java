package com.hospital.encounter.entity;

import com.hospital.doctor.entity.Doctor;
import com.hospital.patient.entity.Patient;
import com.hospital.encounter.enums.EncounterStatus;
import com.hospital.encounter.enums.EncounterType;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "encounters",
    indexes = {
        @Index(name = "idx_encounter_patient",
            columnList = "patient_id, started_at"),
        @Index(name = "idx_encounter_doctor",
            columnList = "doctor_id")
    }
)
public class Encounter {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EncounterType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EncounterStatus status = EncounterStatus.IN_PROGRESS;

    @Column(length = 2000)
    private String chiefComplaint;

    @Column(length = 5000)
    private String clinicalNotes;

    @Column(nullable = false)
    private Instant startedAt;

    private Instant endedAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;

        if (startedAt == null) {
            startedAt = now;
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() { return id; }

    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }

    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor doctor) { this.doctor = doctor; }

    public EncounterType getType() { return type; }
    public void setType(EncounterType type) { this.type = type; }

    public EncounterStatus getStatus() { return status; }
    public void setStatus(EncounterStatus status) { this.status = status; }

    public String getChiefComplaint() { return chiefComplaint; }
    public void setChiefComplaint(String value) { chiefComplaint = value; }

    public String getClinicalNotes() { return clinicalNotes; }
    public void setClinicalNotes(String value) { clinicalNotes = value; }

    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant value) { startedAt = value; }

    public Instant getEndedAt() { return endedAt; }
    public void setEndedAt(Instant value) { endedAt = value; }

    public Instant getCreatedAt() { return createdAt; }
}