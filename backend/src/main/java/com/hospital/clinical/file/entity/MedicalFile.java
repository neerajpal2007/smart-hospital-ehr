package com.hospital.clinical.file.entity;

import com.hospital.clinical.file.enums.MedicalFileCategory;
import com.hospital.encounter.entity.Encounter;
import com.hospital.patient.entity.Patient;
import com.hospital.user.entity.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "medical_files", indexes = {
    @Index(name = "idx_medical_file_patient", columnList = "patient_id, uploaded_at"),
    @Index(name = "idx_medical_file_encounter", columnList = "encounter_id")
})
public class MedicalFile {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "encounter_id")
    private Encounter encounter;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "uploaded_by_user_id", nullable = false)
    private User uploadedBy;

    @Column(name = "object_key", nullable = false, unique = true, length = 200)
    private String objectKey;

    @Column(name = "original_file_name", nullable = false, length = 255)
    private String originalFileName;

    @Column(name = "content_type", nullable = false, length = 120)
    private String contentType;

    @Column(name = "file_size", nullable = false)
    private long fileSize;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private MedicalFileCategory category;

    @Column(length = 1000)
    private String description;

    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private Instant uploadedAt;

    @PrePersist
    void onCreate() {
        if (uploadedAt == null) uploadedAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient value) { patient = value; }
    public Encounter getEncounter() { return encounter; }
    public void setEncounter(Encounter value) { encounter = value; }
    public User getUploadedBy() { return uploadedBy; }
    public void setUploadedBy(User value) { uploadedBy = value; }
    public String getObjectKey() { return objectKey; }
    public void setObjectKey(String value) { objectKey = value; }
    public String getOriginalFileName() { return originalFileName; }
    public void setOriginalFileName(String value) { originalFileName = value; }
    public String getContentType() { return contentType; }
    public void setContentType(String value) { contentType = value; }
    public long getFileSize() { return fileSize; }
    public void setFileSize(long value) { fileSize = value; }
    public MedicalFileCategory getCategory() { return category; }
    public void setCategory(MedicalFileCategory value) { category = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }
    public Instant getUploadedAt() { return uploadedAt; }
}
