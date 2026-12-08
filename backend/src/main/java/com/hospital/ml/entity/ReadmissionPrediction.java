package com.hospital.ml.entity;

import com.hospital.patient.entity.Patient;
import com.hospital.user.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "readmission_predictions",
        indexes = {
                @Index(name = "idx_readmission_patient_created", columnList = "patient_id, created_at")
        }
)
public class ReadmissionPrediction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User createdBy;

    @Column(nullable = false)
    private Integer prediction;

    @Column(name = "prediction_label", nullable = false, length = 80)
    private String predictionLabel;

    @Column(name = "readmission_probability", nullable = false)
    private Double readmissionProbability;

    @Column(name = "readmission_probability_percent", nullable = false)
    private Double readmissionProbabilityPercent;

    @Column(nullable = false)
    private Double threshold;

    @Column(nullable = false, length = 80)
    private String model;

    @Column(nullable = false, length = 500)
    private String disclaimer;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }
    public Integer getPrediction() { return prediction; }
    public void setPrediction(Integer prediction) { this.prediction = prediction; }
    public String getPredictionLabel() { return predictionLabel; }
    public void setPredictionLabel(String predictionLabel) { this.predictionLabel = predictionLabel; }
    public Double getReadmissionProbability() { return readmissionProbability; }
    public void setReadmissionProbability(Double readmissionProbability) { this.readmissionProbability = readmissionProbability; }
    public Double getReadmissionProbabilityPercent() { return readmissionProbabilityPercent; }
    public void setReadmissionProbabilityPercent(Double readmissionProbabilityPercent) { this.readmissionProbabilityPercent = readmissionProbabilityPercent; }
    public Double getThreshold() { return threshold; }
    public void setThreshold(Double threshold) { this.threshold = threshold; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getDisclaimer() { return disclaimer; }
    public void setDisclaimer(String disclaimer) { this.disclaimer = disclaimer; }
    public Instant getCreatedAt() { return createdAt; }
}
