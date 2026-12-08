package com.hospital.quality.entity;

import com.hospital.quality.enums.DataQualityAlertStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "data_quality_alerts", indexes = {
    @Index(name = "idx_quality_alert_created", columnList = "created_at"),
    @Index(name = "idx_quality_alert_status", columnList = "status")
})
public class DataQualityAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "report_id", nullable = false, length = 36)
    private String reportId;

    @Column(nullable = false, length = 30)
    private String severity;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private DataQualityAlertStatus status = DataQualityAlertStatus.OPEN;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "acknowledged_at")
    private Instant acknowledgedAt;

    @Column(name = "acknowledged_by", length = 100)
    private String acknowledgedBy;

    protected DataQualityAlert() {}

    public DataQualityAlert(String reportId, String severity, String title, String description) {
        this.reportId = reportId;
        this.severity = severity;
        this.title = title;
        this.description = description;
        this.status = DataQualityAlertStatus.OPEN;
        this.createdAt = Instant.now();
    }

    public void acknowledge(String username) {
        if (this.status == DataQualityAlertStatus.ACKNOWLEDGED) {
            return;
        }
        this.status = DataQualityAlertStatus.ACKNOWLEDGED;
        this.acknowledgedAt = Instant.now();
        this.acknowledgedBy = username;
    }

    public UUID getId() { return id; }
    public String getReportId() { return reportId; }
    public String getSeverity() { return severity; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public DataQualityAlertStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getAcknowledgedAt() { return acknowledgedAt; }
    public String getAcknowledgedBy() { return acknowledgedBy; }
}
