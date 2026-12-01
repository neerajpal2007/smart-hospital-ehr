package com.hospital.admission.entity;

import com.hospital.admission.enums.AdmissionStatus;
import com.hospital.bed.entity.Bed;
import com.hospital.doctor.entity.Doctor;
import com.hospital.patient.entity.Patient;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "admissions",
    indexes = {
        @Index(name = "idx_admission_patient_status",
            columnList = "patient_id, status"),
        @Index(name = "idx_admission_bed_status",
            columnList = "bed_id, status")
    }
)
public class Admission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doctor_id", nullable = false)
    private Doctor attendingDoctor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bed_id", nullable = false)
    private Bed bed;

    @Column(nullable = false)
    private Instant admissionDateTime;

    private Instant dischargeDateTime;

    @Column(nullable = false, length = 1000)
    private String admissionReason;

    @Column(length = 2000)
    private String diagnosisSummary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AdmissionStatus status = AdmissionStatus.ADMITTED;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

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
    public void setPatient(Patient patient) { this.patient = patient; }
    public Doctor getAttendingDoctor() { return attendingDoctor; }
    public void setAttendingDoctor(Doctor doctor) { this.attendingDoctor = doctor; }
    public Bed getBed() { return bed; }
    public void setBed(Bed bed) { this.bed = bed; }
    public Instant getAdmissionDateTime() { return admissionDateTime; }
    public void setAdmissionDateTime(Instant value) { this.admissionDateTime = value; }
    public Instant getDischargeDateTime() { return dischargeDateTime; }
    public void setDischargeDateTime(Instant value) { this.dischargeDateTime = value; }
    public String getAdmissionReason() { return admissionReason; }
    public void setAdmissionReason(String value) { this.admissionReason = value; }
    public String getDiagnosisSummary() { return diagnosisSummary; }
    public void setDiagnosisSummary(String value) { this.diagnosisSummary = value; }
    public AdmissionStatus getStatus() { return status; }
    public void setStatus(AdmissionStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
}