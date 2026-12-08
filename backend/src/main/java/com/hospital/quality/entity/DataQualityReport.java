package com.hospital.quality.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "data_quality_reports")
public class DataQualityReport {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, updatable = false)
    private Instant assessedAt;

    @Column(nullable = false)
    private long patientsAssessed;

    @Column(nullable = false)
    private long diagnosesAssessed;

    @Column(nullable = false)
    private long observationsAssessed;

    @Column(nullable = false)
    private long issuesFound;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal qualityScore;

    protected DataQualityReport() {}

    public DataQualityReport(long patients, long diagnoses, long observations,
                             long issues, BigDecimal score) {
        this.assessedAt = Instant.now();
        this.patientsAssessed = patients;
        this.diagnosesAssessed = diagnoses;
        this.observationsAssessed = observations;
        this.issuesFound = issues;
        this.qualityScore = score;
    }

    public UUID getId() { return id; }
    public Instant getAssessedAt() { return assessedAt; }
    public long getPatientsAssessed() { return patientsAssessed; }
    public long getDiagnosesAssessed() { return diagnosesAssessed; }
    public long getObservationsAssessed() { return observationsAssessed; }
    public long getIssuesFound() { return issuesFound; }
    public BigDecimal getQualityScore() { return qualityScore; }
}
