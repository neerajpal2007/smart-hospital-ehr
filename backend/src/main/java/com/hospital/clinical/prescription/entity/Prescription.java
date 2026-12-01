package com.hospital.clinical.prescription.entity;

import com.hospital.clinical.prescription.enums.PrescriptionStatus;
import com.hospital.doctor.entity.Doctor;
import com.hospital.encounter.entity.Encounter;
import com.hospital.patient.entity.Patient;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "prescriptions", indexes = {
    @Index(name = "idx_prescription_patient", columnList = "patient_id, issued_at"),
    @Index(name = "idx_prescription_encounter", columnList = "encounter_id"),
    @Index(name = "idx_prescription_doctor", columnList = "doctor_id")
})
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor doctor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "encounter_id", nullable = false)
    private Encounter encounter;

    @OneToMany(mappedBy = "prescription", cascade = CascadeType.ALL,
               orphanRemoval = true)
    private List<PrescriptionItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PrescriptionStatus status = PrescriptionStatus.ISSUED;

    @Column(length = 2000)
    private String notes;

    @Column(name = "issued_at", nullable = false, updatable = false)
    private Instant issuedAt;

    @Column(name = "cancelled_at")
    private Instant cancelledAt;

    @Column(name = "cancellation_reason", length = 1000)
    private String cancellationReason;

    @PrePersist
    void onCreate() {
        if (issuedAt == null) issuedAt = Instant.now();
    }

    public void addItem(PrescriptionItem item) {
        items.add(item);
        item.setPrescription(this);
    }

    public UUID getId() { return id; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient value) { patient = value; }
    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor value) { doctor = value; }
    public Encounter getEncounter() { return encounter; }
    public void setEncounter(Encounter value) { encounter = value; }
    public List<PrescriptionItem> getItems() { return items; }
    public PrescriptionStatus getStatus() { return status; }
    public void setStatus(PrescriptionStatus value) { status = value; }
    public String getNotes() { return notes; }
    public void setNotes(String value) { notes = value; }
    public Instant getIssuedAt() { return issuedAt; }
    public Instant getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(Instant value) { cancelledAt = value; }
    public String getCancellationReason() { return cancellationReason; }
    public void setCancellationReason(String value) { cancellationReason = value; }
}
