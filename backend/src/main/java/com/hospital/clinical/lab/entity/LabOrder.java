package com.hospital.clinical.lab.entity;

import com.hospital.clinical.lab.enums.LabOrderStatus;
import com.hospital.doctor.entity.Doctor;
import com.hospital.encounter.entity.Encounter;
import com.hospital.patient.entity.Patient;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "lab_orders", indexes = {
    @Index(name = "idx_lab_order_patient", columnList = "patient_id, ordered_at"),
    @Index(name = "idx_lab_order_encounter", columnList = "encounter_id")
})
public class LabOrder {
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

    @OneToMany(mappedBy = "labOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LabTestResult> tests = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private LabOrderStatus status = LabOrderStatus.ORDERED;

    @Column(length = 1000)
    private String clinicalIndication;

    @Column(nullable = false, updatable = false)
    private Instant orderedAt;

    private Instant sampleCollectedAt;
    private Instant completedAt;
    private Instant reviewedAt;

    @Column(length = 1000)
    private String reviewNotes;

    @PrePersist
    void onCreate() {
        if (orderedAt == null) orderedAt = Instant.now();
    }

    public void addTest(LabTestResult test) {
        tests.add(test);
        test.setLabOrder(this);
    }

    public UUID getId() { return id; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient v) { patient = v; }
    public Doctor getDoctor() { return doctor; }
    public void setDoctor(Doctor v) { doctor = v; }
    public Encounter getEncounter() { return encounter; }
    public void setEncounter(Encounter v) { encounter = v; }
    public List<LabTestResult> getTests() { return tests; }
    public LabOrderStatus getStatus() { return status; }
    public void setStatus(LabOrderStatus v) { status = v; }
    public String getClinicalIndication() { return clinicalIndication; }
    public void setClinicalIndication(String v) { clinicalIndication = v; }
    public Instant getOrderedAt() { return orderedAt; }
    public Instant getSampleCollectedAt() { return sampleCollectedAt; }
    public void setSampleCollectedAt(Instant v) { sampleCollectedAt = v; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant v) { completedAt = v; }
    public Instant getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(Instant v) { reviewedAt = v; }
    public String getReviewNotes() { return reviewNotes; }
    public void setReviewNotes(String v) { reviewNotes = v; }
}
